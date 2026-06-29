package com.lazoriks.auditagent.domain;

public record PolicyRule(
        String category,
        double perItemLimit,
        boolean receiptRequired,
        String notes
) {}
