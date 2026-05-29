package com.acme.sastlab.controller;

import com.acme.sastlab.repository.DocumentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/unmatched/admin")
public class UnmatchedAdminController {
    private final DocumentRepository documentRepository;

    public UnmatchedAdminController(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    /**
     * VULNERABLE: CWE-306 / CWE-862.
     * This administrative endpoint is outside the only SecurityFilterChain's securityMatcher patterns.
     * Because no catch-all SecurityFilterChain exists, it is not protected by Spring Security.
     */
    @PostMapping("/reindex")
    public ResponseEntity<String> reindexAllDocuments() {
        long count = documentRepository.count();
        return ResponseEntity.ok("Reindexed " + count + " documents");
    }
}
