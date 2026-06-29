package com.lazoriks.auditagent.domain;

public record ExpenseClaim(
        String claimId,
        String employeeId,
        String category,
        double amount,
        String currency,
        String date,
        String description,
        boolean hasReceipt
) {}
