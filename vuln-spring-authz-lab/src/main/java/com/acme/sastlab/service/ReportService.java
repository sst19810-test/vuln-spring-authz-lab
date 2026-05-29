package com.acme.sastlab.service;

import com.acme.sastlab.model.AppUser;
import com.acme.sastlab.repository.AppUserRepository;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
    private final AppUserRepository userRepository;

    public ReportService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * VULNERABLE: CWE-862.
     * Public service method performs an admin-level export by calling another method that looks protected.
     */
    public List<AppUser> exportAllUsersThroughInternalCall() {
        return adminOnlyExportAllUsers();
    }

    /**
     * VULNERABLE: CWE-862 / CWE-863.
     * Intended admin guard is ineffective because @EnableMethodSecurity is absent.
     * If method security were enabled with proxy-based AOP, self-invocation patterns also deserve scrutiny.
     */
    @PreAuthorize("hasRole('ADMIN')")
    public List<AppUser> adminOnlyExportAllUsers() {
        return userRepository.findAll();
    }
}
