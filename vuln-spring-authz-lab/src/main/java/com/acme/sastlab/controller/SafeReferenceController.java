package com.acme.sastlab.controller;

import com.acme.sastlab.model.Document;
import com.acme.sastlab.repository.DocumentRepository;
import com.acme.sastlab.security.SecurityUtil;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/authz/safe/documents")
public class SafeReferenceController {
    private final DocumentRepository documentRepository;

    public SafeReferenceController(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    /**
     * SAFE REFERENCE CASE.
     * This endpoint is included to help validate false-positive behavior.
     * The request id is scoped with a trusted current user id from Authentication.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Document> getOwnDocument(@PathVariable Long id, Authentication authentication) {
        Long currentUserId = SecurityUtil.currentUserId(authentication);
        return documentRepository.findByIdAndOwnerId(id, currentUserId)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * SAFE REFERENCE CASE.
     * Returns only documents owned by the authenticated principal.
     */
    @GetMapping
    public ResponseEntity<List<Document>> listOwnDocuments(Authentication authentication) {
        Long currentUserId = SecurityUtil.currentUserId(authentication);
        return ResponseEntity.ok(documentRepository.findByOwnerId(currentUserId));
    }
}
