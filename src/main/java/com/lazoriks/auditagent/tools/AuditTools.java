package com.lazoriks.auditagent.tools;

import com.lazoriks.auditagent.data.AuditDataStore;
import com.lazoriks.auditagent.domain.Employee;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import com.lazoriks.auditagent.domain.PolicyRule;
import com.lazoriks.auditagent.vector.ClaimIndexer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tools the agent can call during its reasoning loop. Each method is exposed to
 * the LLM via @Tool; the model decides when to call them. Every call is logged so
 * the full reasoning trace is auditable (governance / explainability).
 *
 * Phase 2: duplicate detection is now semantic (pgvector) instead of exact match.
 */
@Component
public class AuditTools {

    private static final Logger log = LoggerFactory.getLogger(AuditTools.class);
    private final AuditDataStore store;
    private final ClaimIndexer claimIndexer;

    public AuditTools(AuditDataStore store, ClaimIndexer claimIndexer) {
        this.store = store;
        this.claimIndexer = claimIndexer;
    }

    @Tool(description = "Look up the expense policy rule for a spend category (per-item limit, whether a receipt is required).")
    public PolicyRule getPolicyRule(
            @ToolParam(description = "Spend category, e.g. meals, taxi, hotel, software, office") String category) {
        PolicyRule rule = store.policy(category);
        log.info("[tool] getPolicyRule({}) -> {}", category, rule);
        return rule;
    }

    @Tool(description = "Look up an employee's remaining monthly expense budget.")
    public Employee getEmployee(
            @ToolParam(description = "Employee id, e.g. E-001") String employeeId) {
        Employee e = store.employee(employeeId);
        log.info("[tool] getEmployee({}) -> {}", employeeId, e);
        return e;
    }

    @Tool(description = "Find semantically similar prior claims by the same employee (possible duplicates), even when worded differently.")
    public List<String> findSimilarClaims(
            @ToolParam(description = "Employee id") String employeeId,
            @ToolParam(description = "Spend category") String category,
            @ToolParam(description = "Claim amount") double amount,
            @ToolParam(description = "Free-text description of the claim") String description) {
        ExpenseClaim probe = new ExpenseClaim("probe", employeeId, category, amount, "EUR", "", description, true);
        List<String> matches = claimIndexer.findSimilar(probe, 3, 0.82);
        log.info("[tool] findSimilarClaims({}, {}) -> {}", employeeId, description, matches);
        return matches;
    }
}
