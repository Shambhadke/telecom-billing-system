package com.nexustel.reporting.web;

import com.nexustel.common.RequestAuth;
import com.nexustel.reporting.service.ReportingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ReportingController {
    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/api/reports/dashboard")
    public Map<String, Object> dashboard(HttpServletRequest request) {
        return reportingService.dashboard(RequestAuth.role(request), RequestAuth.userId(request));
    }
}
