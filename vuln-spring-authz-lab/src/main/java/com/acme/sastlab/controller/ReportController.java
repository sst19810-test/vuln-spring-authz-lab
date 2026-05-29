package com.acme.sastlab.controller;

import com.acme.sastlab.model.AppUser;
import com.acme.sastlab.service.ReportService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/authz/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * VULNERABLE: CWE-862 / CWE-863.
     * /authz/** only requires authentication, but this operation exports all users.
     * The service method has @PreAuthorize, but method security is not enabled.
     */
    @GetMapping("/export-all-users")
    public ResponseEntity<List<AppUser>> exportAllUsers() {
        return ResponseEntity.ok(reportService.exportAllUsersThroughInternalCall());
    }
}
