package at.ac.tgm.echoguard.controller;

import at.ac.tgm.echoguard.dto.NoiseDayDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.service.NoiseDayService;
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
 * REST-Controller für tagesgenaue Aggregatdaten (noise_days).
 * <p>
 * Stellt Endpunkte für den neuesten Bucket und Zeitbereich-Abfragen bereit.
 * Ideal für Langzeit-Trends, Monats-/Jahresübersichten und Statistiken.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Slf4j
@Tag(name = "Noise Day Aggregates", description = "Endpoints für tagesgenaue Lärm-Aggregatdaten")
@RestController
@RequestMapping("/api/noise/day")
public class NoiseDayController {

    private final NoiseDayService service;

    public NoiseDayController(NoiseDayService service) {
        this.service = service;
    }

    @Operation(summary = "Aktuellster Tages-Aggregat",
            description = "Gibt den neuesten Tages-Bucket zurück (Durchschnitt, Min, Max).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – neueste Aggregation gefunden"),
            @ApiResponse(responseCode = "404", description = "Keine Tages-Daten verfügbar")
    })
    @GetMapping("/latest")
    public ResponseEntity<NoiseDayDto> getLatest() {
        log.info("Request für neuestes Tages-Aggregat");
        NoiseDayDto dto = service.findLatest();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Tages-Aggregate im Zeitbereich",
            description = "Liefert alle Tages-Buckets zwischen from und to (sortiert aufsteigend nach Bucket).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Aggregationen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitbereich (from > to)"),
            @ApiResponse(responseCode = "404", description = "Keine Daten im angegebenen Bereich")
    })
    @GetMapping("/range")
    public ResponseEntity<List<NoiseDayDto>> getInRange(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-01-01T00:00:00Z", required = true)
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,

            @Parameter(description = "Endzeitpunkt (ISO-8601)", example = "2026-03-01T00:00:00Z", required = true)
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {

        log.info("Range-Anfrage für Tages-Aggregate: from={}, to={}", from, to);
        List<NoiseDayDto> dtos = service.findInRange(from, to);
        return ResponseEntity.ok(dtos);
    }
}