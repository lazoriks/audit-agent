package com.lazoriks.auditagent.web;

import com.lazoriks.auditagent.agent.AuditAgent;
import com.lazoriks.auditagent.domain.AuditResult;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import com.lazoriks.auditagent.judge.DecisionJudge;
import com.lazoriks.auditagent.judge.JudgeVerdict;
import com.lazoriks.auditagent.metrics.AuditMetrics;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditAgent agent;
    private final AuditMetrics metrics;
    private final DecisionJudge judge;

    public AuditController(AuditAgent agent, AuditMetrics metrics, DecisionJudge judge) {
        this.agent = agent;
        this.metrics = metrics;
        this.judge = judge;
    }

    @PostMapping
    public AuditResult audit(@RequestBody ExpenseClaim claim) {
        AuditResult result = agent.audit(claim);
        metrics.record(claim.claimId(), result);
        return result;
    }

    /** Phase 4: audit, then have the LLM-as-a-judge score the decision. */
    @PostMapping("/judged")
    public Map<String, Object> auditAndJudge(@RequestBody ExpenseClaim claim) {
        AuditResult result = agent.audit(claim);
        metrics.record(claim.claimId(), result);
        JudgeVerdict verdict = judge.judge(claim, result);
        return Map.of("result", result, "verdict", verdict);
    }
}
