package com.lazoriks.auditagent.domain;

public record Employee(
        String employeeId,
        String name,
        String department,
        double monthlyBudgetRemaining
) {}
