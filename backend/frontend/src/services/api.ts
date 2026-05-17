import { ref } from "vue";
import SockJS from "sockjs-client";
import Stomp from "stompjs";

export interface NoiseData {
  value: number;
  time: string;
  status: string;
  threshold_yellow: number;
  threshold_red: number;
  is_alarm: boolean;
  ideal: number;
}

export interface NoiseEventDto {
  event_id: number;
  start_time: string;
  end_time: string | null;
  max_db: number;
  avg_db: number;
  status: 'GREEN' | 'YELLOW' | 'RED';
}

export interface SensorRawData {
  timestamp: string;
  value: number;
  host: string;
  topic: string;
}

export async function fetchDailyWarnings(): Promise<NoiseEventDto[]> {
  try {
    const response = await fetch("http://localhost:9080/api/noise/events/recent");
    if (response.status === 204) return [];
    const data = await response.json();

    return data.map((event: any) => {
      
      const id = event.event_id || event.eventId;
      const dbValue = event.max_db || event.maxDb || 0;
      const startTime = event.start_time || event.startTime;

      let computedStatus: 'RED' | 'YELLOW' | 'GREEN' = 'GREEN';
      if (dbValue >= 80) computedStatus = 'RED';
      else if (dbValue >= 60) computedStatus = 'YELLOW';

      return {
        ...event,
        event_id: id,
        max_db: dbValue,
        start_time: startTime,
        status: computedStatus
      };
    });
  } catch (error) {
    console.error("Fehler beim Laden:", error);
    return [];
  }
}

export async function fetchLatestAnalysisSingle(): Promise<NoiseData | null> {
  try {
    const response = await fetch("http://localhost:9080/api/analysis/latest");
    if (response.status === 404 || response.status === 204) return null;
    return await response.json();
  } catch (e) {
    console.error("Fehler beim Abrufen der neuesten Analyse:", e);
    return null;
  }
}

export function useNoiseWebSocket() {
  const noiseValue = ref<number>(0); // Start bei 0
  const isConnected = ref(false);
  const noiseData = ref<NoiseData | null>(null); 
  let stompClient: any = null;

  const connect = () => {
    const socket = new SockJS("http://localhost:9080/ws/noise");
    stompClient = Stomp.over(socket);

    // Debugging 
    stompClient.debug = (msg: string) => console.log("STOMP:", msg);

    stompClient.connect({}, () => {
      isConnected.value = true;
      console.log(" Verbunden! Abonniere Kanäle...");

      // 1. Gauge (Rohdaten)
      stompClient.subscribe("/topic/sensor-raw", (payload: any) => {
        console.log("!!! RAW DATA ARRIVED !!!", payload.body); // Diese Zeile hinzufügen
        const raw = JSON.parse(payload.body);
        noiseValue.value = raw.value;
      });
      

      // 2. Tabelle (Analyse)
      stompClient.subscribe("/topic/sensor-analysis", (payload: any) => {
        const analysis = JSON.parse(payload.body);
        console.log("Analyse für Tabelle empfangen:", analysis);
        noiseData.value = analysis; 
      });

    }, (error: any) => {
      isConnected.value = false;
      console.error("Verbindung verloren:", error);
      setTimeout(connect, 5000); 
    });
  };

  const disconnect = () => {
    if (stompClient) stompClient.disconnect();
  };

  return { noiseValue, noiseData, isConnected, connect, disconnect };
}