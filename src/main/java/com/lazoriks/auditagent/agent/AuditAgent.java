package com.lazoriks.auditagent.agent;

import com.lazoriks.auditagent.domain.AuditResult;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import com.lazoriks.auditagent.persistence.DecisionRepository;
import com.lazoriks.auditagent.tools.AuditTools;
import com.lazoriks.auditagent.vector.ClaimIndexer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * The agent. It gives the LLM a goal and tools and lets it loop
 * (reason -> call a tool -> observe -> repeat) until it returns a structured decision.
 * Spring AI drives the tool-calling loop.
 *
 * Phase 2/3: after deciding, the claim is persisted (memory) and indexed (so it can
 * be detected as a future duplicate).
 */
@Service
public class AuditAgent {

    private static final String SYSTEM_PROMPT = """
            You are an expense-audit assistant for a financial-services organisation.
            For each expense claim you must decide: APPROVE, REJECT, or ESCALATE.

            Use the available tools to gather evidence before deciding:
              - get the policy rule for the claim's category (per-item limit, receipt requirement);
              - get the employee's remaining monthly budget;
              - check for semantically similar prior claims (possible duplicates).

            Decision guidance:
              - APPROVE when within the policy limit, within budget, with a receipt if required,
                and not a likely duplicate.
              - REJECT when it clearly breaches policy (over the per-item limit, or a required
                receipt is missing) with no ambiguity.
              - ESCALATE to a human when something is suspicious or uncertain: a possible
                duplicate, exceeding remaining budget, an unknown category, or low confidence.

            Always explain your reasoning step by step, citing the policy figures and tool
            results you relied on. Never invent policy values - if a tool returns nothing,
            treat the category as unknown and ESCALATE.
            """;

    private final ChatClient chatClient;
    private final DecisionRepository decisions;
    private final ClaimIndexer indexer;

    public AuditAgent(ChatClient.Builder builder, AuditTools tools,
                      DecisionRepository decisions, ClaimIndexer indexer) {
        this.chatClient = builder.defaultSystem(SYSTEM_PROMPT).defaultTools(tools).build();
        this.decisions = decisions;
        this.indexer = indexer;
    }

    public AuditResult audit(ExpenseClaim claim) {
        String userMessage = """
                Audit this expense claim and return your decision.

                claimId: %s
                employeeId: %s
                category: %s
                amount: %.2f %s
                date: %s
                description: %s
                hasReceipt: %s
                """.formatted(
                claim.claimId(), claim.employeeId(), claim.category(),
                claim.amount(), claim.currency(), claim.date(),
                claim.description(), claim.hasReceipt());

        AuditResult result = chatClient.prompt()
                .user(userMessage)
                .call()
                .entity(AuditResult.class);

        decisions.save(claim, result);   // memory
        indexer.index(claim);            // future duplicate detection
        return result;
    }
}
