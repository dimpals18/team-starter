package com.teamstarter.backend.controller;

import com.teamstarter.backend.service.ApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController
@RequestMapping("/api/applications")
public class ApplicationApprovalController {

    private final ApplicationService applicationService;

    public ApplicationApprovalController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/{applicationId}/approve")
    public ResponseEntity<Void> approveApplication(
            @PathVariable Long applicationId,
            Principal principal) {

        applicationService.approveApplication(
                applicationId,
                principal.getName()
        );

        return ResponseEntity.noContent().build();
    }
}