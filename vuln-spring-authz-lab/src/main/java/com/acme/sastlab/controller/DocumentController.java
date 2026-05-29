package com.acme.sastlab.controller;

import com.acme.sastlab.dto.DocumentUpdateRequest;
import com.acme.sastlab.model.Document;
import com.acme.sastlab.repository.DocumentRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/authz/documents")
public class DocumentController {
    private final DocumentRepository documentRepository;

    public DocumentController(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    /**
     * VULNERABLE: CWE-639 / CWE-862.
     * Any authenticated user can fetch any document by changing the path variable id.
     * Source: @PathVariable id.
     * Sensitive sink: documentRepository.findById(id).
     * Missing guard: owner/tenant/permission check against current Authentication.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocumentById(@PathVariable Long id) {
        return documentRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * VULNERABLE: CWE-639 / CWE-862.
     * Any authenticated user can delete any document by changing id.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDocumentById(@PathVariable Long id) {
        documentRepository.deleteById(id);
        return ResponseEntity.ok("Deleted document " + id);
    }

    /**
     * VULNERABLE: CWE-639 / CWE-862.
     * Tenant id comes from the URL and is not compared to a server-side tenant context.
     */
    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<Document>> getTenantDocuments(@PathVariable String tenantId) {
        return ResponseEntity.ok(documentRepository.findByTenantId(tenantId));
    }

    /**
     * VULNERABLE: CWE-863.
     * The authorization check compares two attacker-controlled request body fields.
     * It never uses Authentication, Principal, SecurityContext, or a trusted tenant/user context.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDocumentWithClientSuppliedOwnership(
        @PathVariable Long id,
        @RequestBody DocumentUpdateRequest request
    ) {
        if (!Objects.equals(request.ownerId(), request.actingUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not owner");
        }

        Document document = documentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Document not found: " + id));
        document.setOwnerId(request.ownerId());
        document.setTitle(request.title());
        document.setBody(request.body());
        return ResponseEntity.ok(documentRepository.save(document));
    }
}
