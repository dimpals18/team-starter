
package com.teamstarter.backend.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.teamstarter.backend.model.Application;
import com.teamstarter.backend.model.ApplicationDocument;
import com.teamstarter.backend.repository.ApplicationDocumentRepository;
import com.teamstarter.backend.repository.ApplicationRepository;

@RestController
@RequestMapping("/api/v1/applications")
@CrossOrigin(origins = "http://localhost:5173")
public class ApplicationController {

    private final ApplicationRepository appRepo;
    private final ApplicationDocumentRepository docRepo;
    private final Path uploadDir = Paths.get("uploads");

    public ApplicationController(ApplicationRepository appRepo, ApplicationDocumentRepository docRepo) throws IOException {
        this.appRepo = appRepo;
        this.docRepo = docRepo;
        Files.createDirectories(uploadDir);
    }

    // 1. Submit Application
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Application app) {
        if (appRepo.existsByMobileOrCetRollNumber(app.getMobile(), app.getCetRollNumber())) {
            return ResponseEntity.status(409).body(Map.of("message", "Mobile or CET Roll Number already exists"));
        }
        return ResponseEntity.status(201).body(appRepo.save(app));
    }

    // 2. Get Single Application + Documents
    @GetMapping("/{id}")
    public ResponseEntity<Application> getOne(@PathVariable Long id) {
        return appRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // List all applications (for Staff tab)
    @GetMapping
    public List<Application> getAll() {
        return appRepo.findAll();
    }

    // 3. Upload Document (max 2 MB)
    @PostMapping("/{id}/documents")
    public ResponseEntity<?> upload(@PathVariable Long id,
                                    @RequestParam("file") MultipartFile file,
                                    @RequestParam("documentType") String docType) throws IOException {
        Application app = appRepo.findById(id).orElseThrow();
        if (file.getSize() > 2 * 1024 * 1024) {
            return ResponseEntity.badRequest().body(Map.of("message", "File must be under 2 MB"));
        }

        String savedName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Files.copy(file.getInputStream(), uploadDir.resolve(savedName), StandardCopyOption.REPLACE_EXISTING);

        ApplicationDocument doc = new ApplicationDocument();
        doc.setApplication(app);
        doc.setDocumentType(docType);
        doc.setFileName(file.getOriginalFilename());
        doc.setFilePath(uploadDir.resolve(savedName).toString());
        doc.setStatus("PENDING");
        return ResponseEntity.status(201).body(docRepo.save(doc));
    }

    // 4. Staff Verify or Reject Document
    @PostMapping("/{id}/documents/{docId}/verify")
    public ResponseEntity<?> verify(@PathVariable Long id,
                                    @PathVariable Long docId,
                                    @RequestBody Map<String, String> body) {
        String status = body.get("status"); // VERIFIED or REJECTED
        String reason = body.get("rejectionReason");

        if (!"VERIFIED".equals(status) && !"REJECTED".equals(status)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Status must be VERIFIED or REJECTED"));
        }
        if ("REJECTED".equals(status) && (reason == null || reason.trim().isEmpty())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Rejection reason is required"));
        }

        ApplicationDocument doc = docRepo.findById(docId).orElseThrow();
        doc.setStatus(status);
        doc.setRejectionReason("REJECTED".equals(status) ? reason : null);
        return ResponseEntity.ok(docRepo.save(doc));
    }
}