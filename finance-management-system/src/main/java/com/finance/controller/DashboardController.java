package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.DashboardResponse;
import com.finance.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Dashboard APIs", description = "Endpoints for aggregated dashboard financial metrics")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Get aggregated dashboard summary", description = "Delivers total income, total expenses, and current calculated balances. Accessible by ADMIN and ANALYST only.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"success\",\n  \"message\": \"Dashboard metrics successfully fetched\",\n  \"data\": {\n    \"totalIncome\": 12000.00,\n    \"totalExpense\": 3500.00,\n    \"balance\": 8500.00\n  }\n}"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Error occurred", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"error\",\n  \"message\": \"Access Denied. You do not have the required role to access this resource.\",\n  \"errors\": \"Access Denied\"\n}")))
    })
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboardSummary() {
        log.info("Received request to fetch dashboard summary");
        DashboardResponse summary = dashboardService.getDashboardSummary();
        return ResponseEntity.ok(ApiResponse.success("Dashboard metrics successfully fetched", summary));
    }
}
