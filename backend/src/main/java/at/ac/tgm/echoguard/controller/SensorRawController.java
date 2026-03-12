package at.ac.tgm.echoguard.controller;

import at.ac.tgm.echoguard.dto.SensorRawDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.service.SensorRawService;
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
 * REST-Controller für Rohdaten-Abfragen (sensor_data).
 * <p>
 * Stellt Endpunkte für Live-Wert, Zeitbereich-Abfragen und Sampling-Validierung bereit.
 * Der aktuelle Wert dient auch als Fallback für WebSocket-Clients beim initialen Laden.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Slf4j
@Tag(name = "Rohdaten (SensorRaw)", description = "Endpoints für Live- und Historie-Abfragen von Roh-Sensordaten")
@RestController
@RequestMapping("/api/sensor/raw")
public class SensorRawController {

    private final SensorRawService service;

    public SensorRawController(SensorRawService service) {
        this.service = service;
    }

    @Operation(summary = "Aktuellster Rohwert",
            description = "Gibt den neuesten gespeicherten Wert zurück. Ideal als Initial-Load für WebSocket-Clients.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – neueste Messung gefunden"),
            @ApiResponse(responseCode = "404", description = "Keine Rohdaten verfügbar")
    })
    @GetMapping("/latest")
    public ResponseEntity<SensorRawDto> getLatest() {
        log.info("Request für neuesten Rohwert");
        SensorRawDto dto = service.findLatest();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Rohdaten im Zeitbereich",
            description = "Liefert alle Rohwerte zwischen from und to (sortiert aufsteigend nach Timestamp).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Messungen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitbereich (from > to)"),
            @ApiResponse(responseCode = "404", description = "Keine Daten im angegebenen Bereich")
    })
    @GetMapping("/range")
    public ResponseEntity<List<SensorRawDto>> getInRange(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-03-11T00:00:00Z", required = true)
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,

            @Parameter(description = "Endzeitpunkt (ISO-8601)", example = "2026-03-12T00:00:00Z", required = true)
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {

        log.info("Range-Anfrage: from={}, to={}", from, to);
        List<SensorRawDto> dtos = service.findInRange(from, to);
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Validierung der Sampling-Rate",
            description = "Prüft die letzten Samples auf Lücken und loggt Ergebnisse.")
    @ApiResponse(responseCode = "200", description = "Validierung durchgeführt – Details im Server-Log")
    @GetMapping("/validate-sample-rate")
    public ResponseEntity<String> validateSampleRate() {
        log.info("Sampling-Rate-Validierung angefordert");
        service.validateSampleRate();
        return ResponseEntity.ok("Sampling-Rate-Validierung durchgeführt. Details im Server-Log.");
    }
}