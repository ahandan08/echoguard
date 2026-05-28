import json
import datetime
import paho.mqtt.client as mqtt
import psycopg2
import numpy as np
from collections import deque
import sys

# --- KONFIGURATION ---
DEBUG_MODE = True  #auf False für keine Logs
MQTT_BROKER = "mosquitto"
MQTT_TOPIC = "output/sensor_data"
DB_CONFIG = "dbname='echoguard' user='telegraf' password='password' host='timescaledb' port='5432'"

def log(message, force=False):
    """Eigene Log-Funktion: Schreibt nur, wenn DEBUG_MODE aktiv ist oder force=True."""
    if DEBUG_MODE or force:
        print(f"{datetime.datetime.now().strftime('%Y-%m-%d %H:%M:%S')} - {message}", flush=True)

class NoiseAnalyzer:
    def __init__(self):
        self.window = deque(maxlen=120)
        self.alarm_counter = 0
        self.active_event = None
        
        try:
            self.conn = psycopg2.connect(DB_CONFIG)
            self.cursor = self.conn.cursor()
            log("DB-Verbindung erfolgreich.", force=True) # Wichtige Info immer loggen
        except Exception as e:
            log(f"KRITISCHER DB-FEHLER: {e}", force=True)
            sys.exit(1)

    def calculate_thresholds(self):
        if len(self.window) < 20:
            return 60.0, 75.0
        base = min(np.percentile(list(self.window), 25), 55.0)
        return max(base + 10.0, 60.0), 75.0

    def on_message(self, client, userdata, msg):
        try:
            payload = json.loads(msg.payload.decode())
            val = float(payload["fields"]["value"])
            
            # Zeitstempel Fix
            ts_raw = payload.get("timestamp")
            ts = datetime.datetime.fromtimestamp(ts_raw if ts_raw < 1e12 else ts_raw / 1e9, tz=datetime.timezone.utc)
            
            # Debug-Log für jeden Messwert
            log(f"Messwert: {val}dB")

            self.window.append(val)
            ty, tr = self.calculate_thresholds()
            
            status = "GREEN"
            if val >= tr: status = "RED"
            elif val >= ty: status = "YELLOW"
            
            is_alarm = False
            if status == "RED":
                self.alarm_counter += 1
                is_alarm = (self.alarm_counter >= 10)
            else:
                self.alarm_counter = 0

            # DB-Insert
            self.cursor.execute("""
                INSERT INTO public.sensor_analysis (time, value, status, threshold_yellow, threshold_red, ideal, is_alarm)
                VALUES (%s, %s, %s, %s, %s, 45.0, %s)
            """, (ts, val, status, ty, tr, is_alarm))

            # Event Logik
            if is_alarm and self.active_event is None:
                self.active_event = {"start": ts, "vals": [val]}
                log("!!! ALARM GESTARTET !!!", force=True) # Wichtiges Event
            elif self.active_event is not None:
                if status != "RED":
                    e = self.active_event
                    self.cursor.execute("""
                        INSERT INTO public.noise_events (start_time, end_time, max_db, avg_db)
                        VALUES (%s, %s, %s, %s)
                    """, (e["start"], ts, max(e["vals"]), sum(e["vals"])/len(e["vals"])))
                    self.active_event = None
                    log("--- Alarm beendet und in noise_events gespeichert ---", force=True)

            self.conn.commit()

        except Exception as e:
            log(f"Fehler in on_message: {e}", force=True)
            self.conn.rollback()

# Start
log("Analyzer startet...", force=True)
analyzer = NoiseAnalyzer()
client = mqtt.Client(callback_api_version=mqtt.CallbackAPIVersion.VERSION2)
client.username_pw_set("mqttuser", "mqtt1234")
client.on_message = analyzer.on_message
client.connect(MQTT_BROKER, 1883)
client.subscribe(MQTT_TOPIC)
client.loop_forever()
