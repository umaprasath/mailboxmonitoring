package com.pharmacovigilance.mailworkflow.controller;

import com.pharmacovigilance.mailworkflow.service.EmailMonitoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "Email Monitoring", description = "APIs for email monitoring and triggering manual email checks")
@RestController
@RequestMapping("/api/email-monitor")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class EmailMonitorController {

    private final EmailMonitoringService emailMonitoringService;

    @Operation(summary = "Trigger manual email check", 
               description = "Manually triggers an email monitoring cycle to check for new emails immediately")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Email check completed successfully"),
        @ApiResponse(responseCode = "500", description = "Error during email monitoring")
    })
    @PostMapping("/trigger")
    public ResponseEntity<Map<String, String>> triggerEmailCheck() {
        log.info("POST /api/email-monitor/trigger - Manual email check triggered");
        try {
            emailMonitoringService.monitorEmailBox();
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Email monitoring cycle completed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error during manual email check", e);
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Error during email monitoring: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @Operation(summary = "Get monitoring status", 
               description = "Returns the current status of the email monitoring service")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status retrieved successfully")
    })
    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> getMonitoringStatus() {
        log.info("GET /api/email-monitor/status - Getting monitoring status");
        Map<String, String> response = new HashMap<>();
        response.put("status", "active");
        response.put("message", "Email monitoring service is running");
        return ResponseEntity.ok(response);
    }
}

