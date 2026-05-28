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
  status: "GREEN" | "YELLOW" | "RED";
}

export interface SensorRawData {
  timestamp: string;
  value: number;
  host: string;
  topic: string;
}

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:9080";
const WS_URL = `${API_BASE_URL}/ws/noise`;
const FETCH_TIMEOUT_MS = 3500;

// Interner Helper, der Timeouts abfängt und die richtige Backend-URL anhängt
async function fetchJson<T>(path: string): Promise<T | null> {
  const controller = new AbortController();
  const timeout = window.setTimeout(() => controller.abort(), FETCH_TIMEOUT_MS);

  try {
    const response = await fetch(`${API_BASE_URL}${path}`, { signal: controller.signal });
    if (response.status === 204 || response.status === 404) return null;
    if (!response.ok) throw new Error(`Request failed with ${response.status}`);
    return await response.json();
  } finally {
    window.clearTimeout(timeout);
  }
}

/**
 * Mappt die Backend-Daten in das passende Format für das Frontend
 */
function mapNoiseEvents(data: any[]): NoiseEventDto[] {
  return data.map((event: any) => {
    const id = event.event_id || event.eventId;
    const dbValue = event.max_db || event.maxDb || 0;
    const avgValue = event.avg_db || event.avgDb || dbValue;
    const startTime = event.start_time || event.startTime;

    // Statusberechnung (Falls das Backend diesen nicht mitschickt)
    let computedStatus: NoiseEventDto["status"] = "GREEN";
    if (dbValue >= 80) computedStatus = "RED";
    else if (dbValue >= 60) computedStatus = "YELLOW";

    return {
      ...event,
      event_id: id,
      max_db: dbValue,
      avg_db: avgValue,
      start_time: startTime,
      status: computedStatus,
    };
  });
}

// 1. Für den initialen Ladevorgang
export async function fetchDailyWarnings(): Promise<NoiseEventDto[]> {
  try {
    const data = await fetchJson<any[]>("/api/noise/events/recent");
    if (!data) return [];
    return mapNoiseEvents(data);
  } catch (error) {
    console.error("Fehler beim Laden der Warnungen:", error);
    return [];
  }
}

// 2. Für das regelmäßige Polling im Dashboard (Nutzt nun die API_BASE_URL & den Mapper!)
export async function fetchRecentEvents(): Promise<NoiseEventDto[]> {
  try {
    const data = await fetchJson<any[]>("/api/noise/events/recent");
    if (!data) return [];
    return mapNoiseEvents(data);
  } catch (error) {
    console.error("Fehler beim Polling der aktuellsten Events:", error);
    return [];
  }
}

// 3. Falls du die ML-Rohdaten noch direkt abfragen willst
export async function fetchLatestAnalysis(): Promise<NoiseData | null> {
  return await fetchJson<NoiseData>("/api/analysis/latest");
}

// --- AB HIER BLEIBT ALLES KORREKT (Für eventuelle Parallelnutzung von WebSockets) ---

const noiseValue = ref<number>(0);
const isConnected = ref(false);
const noiseData = ref<NoiseData | null>(null);

let stompClient: any = null;
let reconnectTimer: number | null = null;
let reconnectAttempts = 0;
let consumerCount = 0;
let connecting = false;
let manualClose = false;

function clearReconnectTimer() {
  if (reconnectTimer !== null) {
    window.clearTimeout(reconnectTimer);
    reconnectTimer = null;
  }
}

function parsePayload<T>(payload: any): T | null {
  try {
    return JSON.parse(payload.body) as T;
  } catch (error) {
    console.error("WebSocket-Payload konnte nicht gelesen werden:", error);
    return null;
  }
}

function scheduleReconnect() {
  if (manualClose || consumerCount === 0 || reconnectTimer !== null) return;

  const delay = Math.min(1000 * 2 ** reconnectAttempts, 5000);
  reconnectAttempts += 1;
  reconnectTimer = window.setTimeout(() => {
    reconnectTimer = null;
    openConnection();
  }, delay);
}

function handleConnectionLoss(error?: unknown) {
  if (manualClose) return;
  if (error) console.error("WebSocket-Verbindung verloren:", error);
  isConnected.value = false;
  connecting = false;
  stompClient = null;
  scheduleReconnect();
}

function openConnection() {
  if (connecting || isConnected.value) return;

  connecting = true;
  manualClose = false;
  clearReconnectTimer();

  const socket = new SockJS(WS_URL, undefined, {
    transports: ["websocket", "xhr-streaming", "xhr-polling"],
    timeout: 3000,
  } as any);

  stompClient = Stomp.over(socket);
  stompClient.debug = () => { };
  stompClient.heartbeat.outgoing = 10000;
  stompClient.heartbeat.incoming = 10000;

  stompClient.connect({}, () => {
    reconnectAttempts = 0;
    connecting = false;
    isConnected.value = true;

    stompClient.subscribe("/topic/sensor-raw", (payload: any) => {
      const raw = parsePayload<SensorRawData>(payload);
      const nextValue = Number(raw?.value);
      if (Number.isFinite(nextValue)) noiseValue.value = nextValue;
    });

    stompClient.subscribe("/topic/sensor-analysis", (payload: any) => {
      const analysis = parsePayload<NoiseData>(payload);
      if (analysis) noiseData.value = analysis;
    });
  }, handleConnectionLoss);
}

export function useNoiseWebSocket() {
  const connect = () => {
    consumerCount += 1;
    openConnection();
  };

  const disconnect = () => {
    consumerCount = Math.max(0, consumerCount - 1);
    if (consumerCount > 0) return;

    manualClose = true;
    clearReconnectTimer();
    isConnected.value = false;
    connecting = false;

    if (stompClient) {
      try {
        stompClient.disconnect(() => { });
      } catch {
        // Client may already be closed by the browser.
      }
    }

    stompClient = null;
  };

  return { noiseValue, noiseData, isConnected, connect, disconnect };
} 