package at.ac.tgm.echoguard.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class StartupLogger {

    private static final Logger log = LoggerFactory.getLogger(StartupLogger.class);

    @Value("${server.port:8080}")
    private int port;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("""
                ███████╗ ██████╗██╗  ██╗ ██████╗  ██████╗ ██╗   ██╗ █████╗ ██████╗ ██████╗\s
                ██╔════╝██╔════╝██║  ██║██╔═══██╗██╔════╝ ██║   ██║██╔══██╗██╔══██╗██╔══██╗
                █████╗  ██║     ███████║██║   ██║██║  ███╗██║   ██║███████║██████╔╝██║  ██║
                ██╔══╝  ██║     ██╔══██║██║   ██║██║   ██║██║   ██║██╔══██║██╔══██╗██║  ██║
                ███████╗╚██████╗██║  ██║╚██████╔╝╚██████╔╝╚██████╔╝██║  ██║██║  ██║██████╔╝
                ╚══════╝ ╚═════╝╚═╝  ╚═╝ ╚═════╝  ╚═════╝  ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝╚═════╝\s
               
                """);
        log.info("""
                ╔════════════════════════════════════════════════════════════╗
                ║                  EchoGuard Backend ist bereit              ║
                ╟────────────────────────────────────────────────────────────╢
                ║  HTTP:             http://localhost:{}                     ║
                ║  Scalar/OpenAPI:   http://localhost:{}/docs                ║
                ║  WebSocket:        ws://localhost:{}/ws/noise             ║
                ║  Live-Push:        /topic/sensor-raw (~500ms)              ║
                ║  DB:               TimescaleDB (verbunden)                 ║
                ╚════════════════════════════════════════════════════════════╝""",
                port, port, port);
    }
}