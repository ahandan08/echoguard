package at.ac.tgm.echoguard.controller;

import at.ac.tgm.echoguard.dto.DailyNoiseSummaryDto;
import at.ac.tgm.echoguard.service.DailyNoiseSummaryService;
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
 * REST-Controller für tägliche Lärm-Zusammenfassungen (daily_noise_summary).
 * <p>
 * Stellt Endpunkte für die neueste Tageszusammenfassung und Zeitbereich-Abfragen bereit.
 * Ideal für Tagesberichte, Status-Verteilung (GREEN/YELLOW/RED) und Alarm-Statistiken.
 * </p>
 *
 * @author Aron Handan
 * @version 1.1
 */
@Slf4j
@Tag(name = "Daily Noise Summary", description = "Endpoints für tägliche Lärm-Zusammenfassungen und Status-Statistiken")
@RestController
@RequestMapping("/api/noise/summary/daily")
public class DailyNoiseSummaryController {

    private final DailyNoiseSummaryService service;

    public DailyNoiseSummaryController(DailyNoiseSummaryService service) {
        this.service = service;
    }

    @Operation(summary = "Neueste Tageszusammenfassung",
            description = "Gibt die aktuellste tägliche Zusammenfassung zurück (Durchschnitt, Min, Max, Status-Verteilung, Alarme).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – neueste Zusammenfassung gefunden"),
            @ApiResponse(responseCode = "404", description = "Keine Tagesdaten verfügbar")
    })
    @GetMapping("/latest")
    public ResponseEntity<DailyNoiseSummaryDto> getLatest() {
        log.info("Request für neueste tägliche Lärm-Zusammenfassung");
        DailyNoiseSummaryDto dto = service.findLatest();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Tageszusammenfassungen im Zeitbereich",
            description = "Liefert alle täglichen Zusammenfassungen zwischen zwei Zeitpunkten (sortiert aufsteigend nach Bucket).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Erfolgreich – Liste von Zusammenfassungen"),
            @ApiResponse(responseCode = "400", description = "Ungültiger Zeitbereich (start > end)"),
            @ApiResponse(responseCode = "404", description = "Keine Daten im angegebenen Bereich")
    })
    @GetMapping("/range")
    public ResponseEntity<List<DailyNoiseSummaryDto>> getInRange(
            @Parameter(description = "Startzeitpunkt (ISO-8601)", example = "2026-01-01T00:00:00Z", required = true)
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,

            @Parameter(description = "Endzeitpunkt (ISO-8601)", example = "2026-03-01T00:00:00Z", required = true)
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {

        log.info("Range-Anfrage für tägliche Zusammenfassungen: start={}, end={}", start, end);
        List<DailyNoiseSummaryDto> dtos = service.findInRange(start, end);
        return dtos.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(dtos);
    }
}