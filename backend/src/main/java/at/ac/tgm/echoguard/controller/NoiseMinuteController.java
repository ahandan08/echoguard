package at.ac.tgm.echoguard.controller;

import at.ac.tgm.echoguard.dto.NoiseMinuteDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.service.NoiseMinuteService;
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
 * REST-Controller für minutengenaue Aggregatdaten (noise_minutes).
 * <p>
 * Stellt Endpunkte für den neuesten Bucket und Zeitbereich-Abfragen bereit.
 * Ideal für detaillierte Tagesverläufe und kurzfristige Analysen.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Slf4j
@Tag(name = "Noise Minute Aggregates", description = "Endpoints für minutengenaue Lärm-Aggregatdaten")
@RestController
@RequestMapping("/api/noise/minute")
public class NoiseMinuteController {

    private final NoiseMinuteService service;

    public NoiseMinuteController(NoiseMinuteService service) {
        this.service = service;
    }

    @Operation(summary = "Aktuellstes Minuten-Aggregat",
            description = "Gibt den neuesten Minuten-Bucket zurück (Durchschnitt, Min, Max).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – neueste Aggregation gefunden"),
            @ApiResponse(responseCode = "404", description = "Keine Minuten-Daten verfügbar")
    })
    @GetMapping("/latest")
    public ResponseEntity<NoiseMinuteDto> getLatest() {
        log.info("Request für neuestes Minuten-Aggregat");
        NoiseMinuteDto dto = service.findLatest();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Minuten-Aggregate im Zeitbereich",
            description = "Liefert alle Minuten-Buckets zwischen from und to (sortiert aufsteigend nach Bucket).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Aggregationen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitbereich (from > to)"),
            @ApiResponse(responseCode = "404", description = "Keine Daten im angegebenen Bereich")
    })
    @GetMapping("/range")
    public ResponseEntity<List<NoiseMinuteDto>> getInRange(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-03-11T14:00:00Z", required = true)
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,

            @Parameter(description = "Endzeitpunkt (ISO-8601)", example = "2026-03-11T15:00:00Z", required = true)
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {

        log.info("Range-Anfrage für Minuten-Aggregate: from={}, to={}", from, to);
        List<NoiseMinuteDto> dtos = service.findInRange(from, to);
        return ResponseEntity.ok(dtos);
    }
}