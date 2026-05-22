package at.ac.tgm.echoguard.controller;

import at.ac.tgm.echoguard.dto.NoiseHourDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.service.NoiseHourService;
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
 * REST-Controller für stündliche Aggregatdaten (noise_hours).
 * <p>
 * Stellt Endpunkte für den neuesten Bucket und Zeitbereich-Abfragen bereit.
 * Ideal für Tages-/Wochen-Übersichten und mittelfristige Analysen.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Slf4j
@Tag(name = "Noise Hour Aggregates", description = "Endpoints für stündliche Lärm-Aggregatdaten")
@RestController
@RequestMapping("/api/noise/hour")
public class NoiseHourController {

    private final NoiseHourService service;

    public NoiseHourController(NoiseHourService service) {
        this.service = service;
    }

    @Operation(summary = "Aktuellstes Stunden-Aggregat",
            description = "Gibt den neuesten Stunden-Bucket zurück (Durchschnitt, Min, Max).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – neueste Aggregation gefunden"),
            @ApiResponse(responseCode = "404", description = "Keine Stunden-Daten verfügbar")
    })
    @GetMapping("/latest")
    public ResponseEntity<NoiseHourDto> getLatest() {
        log.info("Request für neuestes Stunden-Aggregat");
        NoiseHourDto dto = service.findLatest();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Stunden-Aggregate im Zeitbereich",
            description = "Liefert alle Stunden-Buckets zwischen from und to (sortiert aufsteigend nach Bucket).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Aggregationen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitbereich (from > to)"),
            @ApiResponse(responseCode = "404", description = "Keine Daten im angegebenen Bereich")
    })
    @GetMapping("/range")
    public ResponseEntity<List<NoiseHourDto>> getInRange(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-03-11T12:00:00Z", required = true)
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,

            @Parameter(description = "Endzeitpunkt (ISO-8601)", example = "2026-03-11T18:00:00Z", required = true)
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {

        log.info("Range-Anfrage für Stunden-Aggregate: from={}, to={}", from, to);
        List<NoiseHourDto> dtos = service.findInRange(from, to);
        return ResponseEntity.ok(dtos);
    }
}