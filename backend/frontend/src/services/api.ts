import { ref } from "vue";

import SockJS from "sockjs-client";

import Stomp from "stompjs";



interface NoiseData {
  value: number;
  timestamp: string;

}



export function useNoiseWebSocket() {

  const noiseValue = ref<number>(30);

  const isConnected = ref(false);

  let stompClient: any = null;



  const connect = () => {

    const socket = new SockJS("http://localhost:9080/ws/noise");
    stompClient = Stomp.over(socket);
    stompClient.debug = (str: string) => {

        console.log("STOMP Log:", str);

    };



    stompClient.connect({}, () => {

    console.log("conntected mit WebsocketT");

      isConnected.value = true;

      stompClient.subscribe("/topic/sensor-raw", (payload: any) => {

        const data: NoiseData = JSON.parse(payload.body);

        noiseValue.value = data.value;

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
    isConnected,
    connect,
    disconnect
  };

}

