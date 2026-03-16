package at.ac.tgm.echoguard.controller;

import at.ac.tgm.echoguard.dto.NoiseEventDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.service.NoiseEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

/**
 * REST-Controller für Lärm-Ereignisse und Alarme (noise_events).
 * <p>
 * Stellt Endpunkte für aktive Ereignisse, neueste Ereignisse und Zeitbereich-Abfragen bereit.
 * Ideal für Alarm-Übersichten, Incident-Tracking und Echtzeit-Warnungen.
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
@Slf4j
@Tag(name = "Noise Events & Alarms", description = "Endpoints für Lärm-Ereignisse, Alarme und Warnungen")
@RestController
@RequestMapping("/api/noise/events")
public class NoiseEventController {

    private final NoiseEventService service;

    public NoiseEventController(NoiseEventService service) {
        this.service = service;
    }

    @Operation(summary = "Aktuellste Ereignisse",
            description = "Gibt die neuesten Lärm-Ereignisse zurück (sortiert absteigend nach Startzeit).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste der neuesten Ereignisse"),
            @ApiResponse(responseCode = "204", description = "Keine Ereignisse verfügbar")
    })
    @GetMapping("/recent")
    public ResponseEntity<List<NoiseEventDto>> getRecent(
            @Parameter(description = "Maximale Anzahl der Ereignisse (default: 10)", example = "5")
            @RequestParam(value = "limit", defaultValue = "10") int limit) {

        log.info("Request für die neuesten {} Lärm-Ereignisse", limit);
        List<NoiseEventDto> dtos = service.findRecent(limit);
        return dtos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Aktive (offene) Ereignisse",
            description = "Gibt alle Ereignisse zurück, bei denen noch kein Endzeitpunkt gesetzt ist (laufende Alarme).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste aktiver Ereignisse"),
            @ApiResponse(responseCode = "204", description = "Keine aktiven Ereignisse")
    })
    @GetMapping("/active")
    public ResponseEntity<List<NoiseEventDto>> getActiveEvents() {
        log.info("Request für aktive Lärm-Ereignisse");
        List<NoiseEventDto> dtos = service.findActiveEvents();
        return dtos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Ereignisse seit einem Zeitpunkt",
            description = "Liefert alle Ereignisse ab einem bestimmten Startzeitpunkt (sortiert absteigend).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Ereignissen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitpunkt"),
            @ApiResponse(responseCode = "204", description = "Keine Ereignisse seit diesem Zeitpunkt")
    })
    @GetMapping("/since")
    public ResponseEntity<List<NoiseEventDto>> getSince(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-03-01T00:00:00Z", required = true)
            @RequestParam("since") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant since) {

        log.info("Request für Ereignisse seit {}", since);
        List<NoiseEventDto> dtos = service.findSince(since);
        return dtos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Ereignisse im Zeitbereich",
            description = "Liefert alle Ereignisse zwischen zwei Zeitpunkten (sortiert absteigend nach Startzeit).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Ereignissen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitbereich (start > end)"),
            @ApiResponse(responseCode = "204", description = "Keine Ereignisse im Bereich")
    })
    @GetMapping("/range")
    public ResponseEntity<List<NoiseEventDto>> getInRange(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-03-01T00:00:00Z", required = true)
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,

            @Parameter(description = "Endzeitpunkt (ISO-8601)", example = "2026-03-12T23:59:59Z", required = true)
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {

        log.info("Range-Anfrage für Ereignisse: start={}, end={}", start, end);
        List<NoiseEventDto> dtos = service.findInRange(start, end);
        return dtos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(dtos);
    }
}