package at.ac.tgm.echoguard.controller;

import at.ac.tgm.echoguard.dto.NoiseSecondDto;
import at.ac.tgm.echoguard.exception.DataNotFoundException;
import at.ac.tgm.echoguard.service.NoiseSecondService;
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
 * REST-Controller für sekundengenaue Aggregatdaten (noise_seconds).
 * <p>
 * Stellt Endpunkte für Live-Aggregatwert und Zeitbereich-Abfragen bereit.
 * Die Daten dienen für sehr hochaufgelöste Kurzzeit-Ansichten oder Debugging.
 * </p>
 *
 * @author Aron Handan
 * @version 1.0
 */
@Slf4j
@Tag(name = "Noise Second Aggregates", description = "Endpoints für sekundengenaue Lärm-Aggregatdaten")
@RestController
@RequestMapping("/api/noise/second")
public class NoiseSecondController {

    private final NoiseSecondService service;

    public NoiseSecondController(NoiseSecondService service) {
        this.service = service;
    }

    @Operation(summary = "Aktuellstes Sekunden-Aggregat",
            description = "Gibt den neuesten Sekunden-Bucket zurück (Durchschnitt, Min, Max).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – neueste Aggregation gefunden"),
            @ApiResponse(responseCode = "404", description = "Keine Sekunden-Daten verfügbar")
    })
    @GetMapping("/latest")
    public ResponseEntity<NoiseSecondDto> getLatest() {
        log.info("Request für neuestes Sekunden-Aggregat");
        NoiseSecondDto dto = service.findLatest();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Sekunden-Aggregate im Zeitbereich",
            description = "Liefert alle Sekunden-Buckets zwischen from und to (sortiert aufsteigend nach Bucket).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Aggregationen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitbereich (from > to)"),
            @ApiResponse(responseCode = "404", description = "Keine Daten im angegebenen Bereich")
    })
    @GetMapping("/range")
    public ResponseEntity<List<NoiseSecondDto>> getInRange(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-03-11T14:30:00Z", required = true)
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,

            @Parameter(description = "Endzeitpunkt (ISO-8601)", example = "2026-03-11T14:35:00Z", required = true)
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {

        log.info("Range-Anfrage für Sekunden-Aggregate: from={}, to={}", from, to);
        List<NoiseSecondDto> dtos = service.findInRange(from, to);
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Lückenprüfung in Sekunden-Daten",
            description = "Prüft die letzten Samples auf fehlende Sekunden-Buckets und loggt Ergebnisse.")
    @ApiResponse(responseCode = "200", description = "Prüfung durchgeführt – Details im Server-Log")
    @GetMapping("/check-gaps")
    public ResponseEntity<String> checkForGaps() {
        log.info("Lückenprüfung für Sekunden-Daten angefordert");
        service.checkForGaps();
        return ResponseEntity.ok("Lückenprüfung durchgeführt. Details im Server-Log.");
    }
}