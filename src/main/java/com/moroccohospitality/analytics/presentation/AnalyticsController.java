package com.moroccohospitality.analytics.presentation;

import com.moroccohospitality.analytics.application.AnalyticsService;
import com.moroccohospitality.analytics.presentation.dto.KpiSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Analytics & KPIs", description = "Indicateurs d'activité, taux d'occupation, revenus et durées moyennes")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Obtenir le tableau de bord des indicateurs de performance (KPIs)")
    public ResponseEntity<KpiSummaryResponse> getKpiSummary(@RequestParam(required = false) UUID propertyId) {
        return ResponseEntity.ok(analyticsService.getKpiSummary(propertyId));
    }
}
