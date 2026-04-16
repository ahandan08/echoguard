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
    private static final String CYAN  = "\u001B[36m";
    private static final String RESET = "\u001B[0m";
    private static final String BOLD  = "\u001B[1m";

    @Value("${server.port:9080}")
    private int port;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() throws InterruptedException {
        // Kleine Loading-Animation (ca. 1–1.5 Sekunden)
        String[] spinner = {"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"};
        System.out.print(GREEN + "Starting EchoGuard ");
        for (int i = 0; i < 12; i++) {
            System.out.print("\r" + GREEN + "Starting EchoGuard " + spinner[i % spinner.length] + RESET);
            Thread.sleep(120); // schneller/schöner Spin
        }
        System.out.println("\r" + GREEN + "Starting EchoGuard " + "✔" + RESET);
        System.out.println();

        // Dein großes Banner – Zeile für Zeile, damit nichts abgeschnitten wird
        System.out.println(GREEN + """
                ███████╗ ██████╗██╗  ██╗ ██████╗  ██████╗ ██╗   ██╗ █████╗ ██████╗ ██████╗ 
                ██╔════╝██╔════╝██║  ██║██╔═══██╗██╔════╝ ██║   ██║██╔══██╗██╔══██╗██╔══██╗
                █████╗  ██║     ███████║██║   ██║██║  ███╗██║   ██║███████║██████╔╝██║  ██║
                ██╔══╝  ██║     ██╔══██║██║   ██║██║   ██║██║   ██║██╔══██║██╔══██╗██║  ██║
                ███████╗╚██████╗██║  ██║╚██████╔╝╚██████╔╝╚██████╔╝██║  ██║██║  ██║██████╔╝
                ╚══════╝ ╚═════╝╚═╝  ╚═╝ ╚═════╝  ╚═════╝  ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝╚═════╝ 
                """ + RESET);

        // Info-Box
        System.out.printf(GREEN + """
                ╔════════════════════════════════════════════════════════════╗
                ║                  EchoGuard Backend ist bereit              ║
                ╟────────────────────────────────────────────────────────────╢
                ║  HTTP Server:      http://localhost:%d                   ║
                ║  Swagger UI:       http://localhost:%d/api-docs          ║
                ║  WebSocket:        ws://localhost:%d/ws/noise            ║
                ║  Live-Topic:       /topic/sensor-raw (~500ms)              ║
                ║  Database:         TimescaleDB (verbunden)                 ║
                ╚════════════════════════════════════════════════════════════╝
                """ + RESET, port, port, port);

        System.out.println();
        System.out.println(LocalDateTime.now());
        System.out.println(GREEN + BOLD + "✔ EchoGuard Backend erfolgreich gestartet!" + RESET);
    }
}