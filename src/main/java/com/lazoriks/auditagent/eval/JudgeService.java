package com.lazoriks.auditagent.eval;

import com.lazoriks.auditagent.domain.AuditResult;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Phase 4 - LLM-as-a-judge. A second, independent model call scores the agent's
 * decision and reasoning. It does NOT see the agent's tools - it judges whether the
 * decision and justification are sound, giving an automated quality signal alongside
 * any human-labelled baseline.
 */
@Service
public class JudgeService {

    private static final String JUDGE_PROMPT = """
            You are a senior audit reviewer evaluating an AI agent's decision on an
            expense claim. You are given the claim, the agent's decision (APPROVE,
            REJECT or ESCALATE) and its reasoning.

            Judge ONLY the quality of the decision and reasoning:
              - agrees: would a careful human auditor reach the same decision?
              - score: 1-5 for how sound, complete and well-justified the reasoning is.
              - expectedDecision: the decision you would make.
              - critique: one or two sentences on what is strong or missing.

            Be strict about ungrounded claims and missed risks (duplicates, budget, receipts).
            """;

    private final ChatClient judge;

    public JudgeService(ChatClient.Builder builder) {
        // Separate client: no tools, judging only.
        this.judge = builder.defaultSystem(JUDGE_PROMPT).build();
    }

    public Judgement evaluate(ExpenseClaim claim, AuditResult result) {
        String user = """
                CLAIM: %s | %s | %.2f %s | receipt=%s | %s
                AGENT DECISION: %s
                AGENT REASONING: %s
                """.formatted(
                claim.claimId(), claim.category(), claim.amount(), claim.currency(),
                claim.hasReceipt(), claim.description(),
                result.decision(), result.reasoning());

        return judge.prompt().user(user).call().entity(Judgement.class);
    }
}
