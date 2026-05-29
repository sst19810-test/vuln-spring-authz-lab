package com.acme.sastlab.repository;

import com.acme.sastlab.model.Document;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    Optional<Document> findByIdAndOwnerId(Long id, Long ownerId);
    List<Document> findByOwnerId(Long ownerId);
    List<Document> findByTenantId(String tenantId);
}
