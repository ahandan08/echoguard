import { ref } from "vue";

import SockJS from "sockjs-client";

import Stomp from "stompjs";


// Hier definieren wir die Struktur der empfangenen Daten vom WebSocket vom Backend
interface NoiseData {
  value: number;
  timestamp: string;
  time: string;
  status: string; // 'GREEN', 'YELLOW', 'RED'
  threshold_yellow: number;
  threshold_red: number;
  is_alarm: boolean;
  ideal_value: number;

}

export function useNoiseWebSocket() {
  const noiseValue = ref<number>(30);
  const isConnected = ref(false);
  let stompClient: any = null;
  const noiseData = ref<NoiseData | null>(null);



  const connect = () => {

    const socket = new SockJS("http://localhost:9080/ws/noise");
    stompClient = Stomp.over(socket);

    stompClient.debug = (str: string) => {
        console.log("STOMP Log:", str);
    };

    stompClient.connect({}, () => {
    console.log("conntected mit WebsocketT");
      isConnected.value = true;

      // Raw Data
      stompClient.subscribe("/topic/sensor-raw", (payload: any) => {
        const data: NoiseData = JSON.parse(payload.body);
        noiseValue.value = data.value;
      }); 

      // Analysierte Daten
      stompClient.subscribe("/topic/sensor-analysis", (payload: any) => {
        const data: NoiseData = JSON.parse(payload.body);
        noiseData.value = data;
      });

    }, () => {
      isConnected.value = false;
      setTimeout(connect, 5000);
    });
  };

  const disconnect = () => {
    if (stompClient) stompClient.disconnect();
  };


  return {
    noiseValue,
    noiseData,
    isConnected,
    connect,
    disconnect
  };

}

