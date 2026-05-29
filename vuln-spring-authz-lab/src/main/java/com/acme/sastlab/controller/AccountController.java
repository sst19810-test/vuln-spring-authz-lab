package com.acme.sastlab.controller;

import com.acme.sastlab.dto.TransferRequest;
import com.acme.sastlab.model.Account;
import com.acme.sastlab.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountRepository accountRepository;

    public AccountController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * VULNERABLE: CWE-863 plus CWE-639/CWE-862.
     * The endpoint is public because /api/** is permitAll().
     * It also trusts claimedOwnerId from the request body to authorize the transfer.
     */
    @PostMapping("/{accountId}/transfer")
    public ResponseEntity<?> transferUsingClientSuppliedOwner(
        @PathVariable Long accountId,
        @RequestBody TransferRequest request
    ) {
        Account source = accountRepository.findById(accountId)
            .orElseThrow(() -> new IllegalArgumentException("Source account not found: " + accountId));

        if (!Objects.equals(source.getOwnerId(), request.claimedOwnerId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not account owner");
        }

        Account destination = accountRepository.findById(request.toAccountId())
            .orElseThrow(() -> new IllegalArgumentException("Destination account not found: " + request.toAccountId()));

        BigDecimal amount = request.amount();
        source.setBalance(source.getBalance().subtract(amount));
        destination.setBalance(destination.getBalance().add(amount));
        accountRepository.save(source);
        accountRepository.save(destination);
        return ResponseEntity.ok("Transferred " + amount + " from " + accountId + " to " + request.toAccountId());
    }
}
