package com.lazoriks.auditagent.web;

import com.lazoriks.auditagent.agent.AuditAgent;
import com.lazoriks.auditagent.domain.AuditResult;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import com.lazoriks.auditagent.eval.JudgeService;
import com.lazoriks.auditagent.eval.Judgement;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Phase 4 - audit a claim and have an independent judge model grade the decision. */
@RestController
@RequestMapping("/api/audit")
public class EvaluateController {

    private final AuditAgent agent;
    private final JudgeService judge;

    public EvaluateController(AuditAgent agent, JudgeService judge) {
        this.agent = agent;
        this.judge = judge;
    }

    @PostMapping("/evaluate")
    public Map<String, Object> evaluate(@RequestBody ExpenseClaim claim) {
        AuditResult result = agent.audit(claim);
        Judgement judgement = judge.evaluate(claim, result);
        return Map.of("decision", result, "judgement", judgement);
    }
}
