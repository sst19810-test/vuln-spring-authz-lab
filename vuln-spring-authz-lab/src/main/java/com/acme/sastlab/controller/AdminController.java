package com.acme.sastlab.controller;

import com.acme.sastlab.dto.RoleGrantRequest;
import com.acme.sastlab.model.AppUser;
import com.acme.sastlab.repository.AppUserRepository;
import com.acme.sastlab.service.AdminService;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AppUserRepository userRepository;
    private final AdminService adminService;

    public AdminController(AppUserRepository userRepository, AdminService adminService) {
        this.userRepository = userRepository;
        this.adminService = adminService;
    }

    /**
     * VULNERABLE: CWE-306 / CWE-862 / CWE-863.
     * This should be admin-only, but SecurityConfig permits /api/** before checking /api/admin/**.
     * Source: @PathVariable id.
     * Sensitive sink/action: userRepository.deleteById(id).
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok("Deleted user " + id);
    }

    /**
     * VULNERABLE: CWE-862 / CWE-863.
     * AdminService.disableUser has @PreAuthorize, but @EnableMethodSecurity is intentionally absent.
     * The endpoint is also public because /api/** permitAll shadows the admin rule.
     */
    @PostMapping("/users/{id}/disable")
    public ResponseEntity<AppUser> disableUser(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.disableUser(id));
    }

    /**
     * VULNERABLE: CWE-863.
     * Authorization decision is based on attacker-controlled request body field requestedByRole.
     * An attacker can send {"requestedByRole":"ADMIN"}.
     */
    @PostMapping("/roles/grant")
    public ResponseEntity<String> grantRoleByClientClaim(@RequestBody RoleGrantRequest request) {
        if (!"ADMIN".equalsIgnoreCase(request.requestedByRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins may grant roles");
        }

        AppUser target = userRepository.findById(request.targetUserId())
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + request.targetUserId()));
        target.setRole(request.newRole().toUpperCase(Locale.ROOT));
        userRepository.save(target);
        return ResponseEntity.ok("Granted role " + request.newRole() + " to user " + request.targetUserId());
    }

    /**
     * VULNERABLE: CWE-863.
     * Authorization decision trusts an attacker-controlled HTTP header instead of Authentication/Principal.
     */
    @PostMapping("/users/{id}/role-from-header")
    public ResponseEntity<String> changeRoleUsingClientHeader(
        @PathVariable Long id,
        @RequestParam String newRole,
        @RequestHeader(name = "X-Role", required = false) String claimedRole
    ) {
        if (!"ADMIN".equalsIgnoreCase(claimedRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins may change roles");
        }

        AppUser target = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        target.setRole(newRole.toUpperCase(Locale.ROOT));
        userRepository.save(target);
        return ResponseEntity.ok("Changed role of user " + id + " to " + newRole);
    }
}
