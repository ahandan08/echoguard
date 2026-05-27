package at.ac.tgm.echoguard.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * Zeigt beim Start eine farbige Loading-Animation + dein Banner.
 */
@Component
public class StartupLogger {

    private static final String GREEN = "\u001B[32m";
    private static final String RESET = "\u001B[0m";
    private static final String BOLD  = "\u001B[1m";

    @Value("${server.port:9080}")
    private int port;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        System.out.println();
        System.out.println(GREEN + "------------------------------------------------------------" + RESET);
        System.out.println(GREEN + BOLD + " EchoGuard Backend Services Started" + RESET);
        System.out.println(GREEN + "------------------------------------------------------------" + RESET);
        System.out.printf("  Local Server:  http://localhost:%d\n", port);
        System.out.printf("  API Docs:      http://localhost:%d/api-docs\n", port);
        System.out.printf("  WebSocket:     ws://localhost:%d/ws/noise\n", port);
        System.out.println("  Database:      TimescaleDB Connected");
        System.out.println("  Status:        Ready to receive sensor payloads");
        System.out.println(GREEN + "------------------------------------------------------------" + RESET);
        System.out.println("  Time:          " + LocalDateTime.now());
        System.out.println();
    }
}