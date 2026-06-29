package com.lazoriks.auditagent.persistence;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record DecisionRecord(
        String claimId,
        String employeeId,
        String category,
        BigDecimal amount,
        String decision,
        String reasoning,
        String flags,
        OffsetDateTime decidedAt
) {}
