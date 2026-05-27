package at.ac.tgm.echoguard.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI echoGuardOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EchoGuard API")
                        .version("1.0")
                        .description("""
                                    ## EchoGuard Monitoring System
                                        
                                    Diese API ermöglicht den Zugriff auf Lärmmessdaten in Echtzeit und als historische Aggregate.
                                    
                                    ---
                                    ### Live-Daten via WebSocket
                                    Um die Daten ohne Verzögerung zu sehen, nutze unsere spezialisierte Testumgebung:
                                    
                                    <a href="/websocket-test.html" target="_blank" style="
                                        display: inline-block;
                                        background-color: #58a6ff;
                                        color: white;
                                        padding: 10px 20px;
                                        text-decoration: none;
                                        border-radius: 5px;
                                        font-weight: bold;
                                        margin: 10px 0;">
                                        WebSocket Live-Monitor öffnen
                                    </a>
                                    
                                    **Details zur Verbindung:**
                                    * **Endpoint:** `ws://localhost:9080/ws/noise`
                                    * **Topic:** `/topic/sensor-raw`
                                    * **Protokoll:** STOMP mit SockJS-Fallback
                                    
                                    ---
                                    ### REST-Endpunkte
                                    Die unten aufgeführten Endpunkte liefern aggregierte Daten für Langzeitanalysen.
                                    """)
                        .contact(new Contact().name("Aron Handan")))
                .addServersItem(new Server().url("http://localhost:9080").description("Local"));
    }
}