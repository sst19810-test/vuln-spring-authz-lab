package com.acme.sastlab.dto;

import java.math.BigDecimal;

public record TransferRequest(
    Long toAccountId,
    BigDecimal amount,
    Long claimedOwnerId
) {
}
