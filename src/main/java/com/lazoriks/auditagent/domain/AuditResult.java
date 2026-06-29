package com.lazoriks.auditagent.domain;

import java.util.List;

public record AuditResult(
        Decision decision,
        String reasoning,
        List<String> flags
) {}
