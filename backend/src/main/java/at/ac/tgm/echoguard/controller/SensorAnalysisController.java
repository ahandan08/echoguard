package at.ac.tgm.echoguard.controller;

import at.ac.tgm.echoguard.dto.SensorAnalysisDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.service.SensorAnalysisService;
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
 * REST-Controller für ML-Analyse-Ergebnisse (sensor_analysis).
 * <p>
 * Stellt Endpunkte für das neueste Ergebnis, Zeitbereich-Abfragen und aktuelle Alarme bereit.
 * Ideal für Echtzeit-Status, Schwellwert-Überwachung und Alarm-Tracking.
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
@Slf4j
@Tag(name = "Sensor Analysis & ML Results", description = "Endpoints für ML-basierte Lärm-Analyse-Ergebnisse und Status")
@RestController
@RequestMapping("/api/analysis")
public class SensorAnalysisController {

    private final SensorAnalysisService service;

    public SensorAnalysisController(SensorAnalysisService service) {
        this.service = service;
    }

    @Operation(summary = "Aktuellstes Analyse-Ergebnis",
            description = "Gibt das neueste ML-Analyse-Ergebnis zurück (aktueller Status, Schwellwerte, Alarm).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – neueste Analyse gefunden"),
            @ApiResponse(responseCode = "404", description = "Keine Analyse-Daten verfügbar")
    })
    @GetMapping("/latest")
    public ResponseEntity<SensorAnalysisDto> getLatest() {
        log.info("Request für neuestes ML-Analyse-Ergebnis");
        SensorAnalysisDto dto = service.findLatest();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Analyse-Ergebnisse seit einem Zeitpunkt",
            description = "Liefert alle Ergebnisse ab einem bestimmten Zeitpunkt (sortiert absteigend nach Zeit).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Ergebnissen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitpunkt"),
            @ApiResponse(responseCode = "204", description = "Keine Ergebnisse seit diesem Zeitpunkt")
    })
    @GetMapping("/since")
    public ResponseEntity<List<SensorAnalysisDto>> getSince(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-03-01T00:00:00Z", required = true)
            @RequestParam("since") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant since) {

        log.info("Request für Analyse-Ergebnisse seit {}", since);
        List<SensorAnalysisDto> dtos = service.findSince(since);
        return dtos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Analyse-Ergebnisse im Zeitbereich",
            description = "Liefert alle Ergebnisse zwischen zwei Zeitpunkten (sortiert absteigend nach Zeit).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Ergebnissen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitbereich (start > end)"),
            @ApiResponse(responseCode = "204", description = "Keine Ergebnisse im Bereich")
    })
    @GetMapping("/range")
    public ResponseEntity<List<SensorAnalysisDto>> getInRange(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-03-01T00:00:00Z", required = true)
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,

            @Parameter(description = "Endzeitpunkt (ISO-8601)", example = "2026-03-12T23:59:59Z", required = true)
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {

        log.info("Range-Anfrage für Analyse-Ergebnisse: start={}, end={}", start, end);
        List<SensorAnalysisDto> dtos = service.findInRange(start, end);
        return dtos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Aktuelle Alarme",
            description = "Gibt alle Einträge zurück, bei denen ein Alarm ausgelöst wurde (is_alarm = true).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste aktueller Alarme"),
            @ApiResponse(responseCode = "204", description = "Keine aktiven Alarme")
    })
    @GetMapping("/alarms")
    public ResponseEntity<List<SensorAnalysisDto>> getAlarms() {
        log.info("Request für aktuelle Alarme");
        List<SensorAnalysisDto> dtos = service.findAlarms();
        return dtos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(dtos);
    }
}