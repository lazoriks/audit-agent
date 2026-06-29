package com.lazoriks.auditagent.web;

import com.lazoriks.auditagent.agent.AuditAgent;
import com.lazoriks.auditagent.domain.AuditResult;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditAgent agent;

    public AuditController(AuditAgent agent) {
        this.agent = agent;
    }

    @PostMapping
    public AuditResult audit(@RequestBody ExpenseClaim claim) {
        return agent.audit(claim);
    }
}
