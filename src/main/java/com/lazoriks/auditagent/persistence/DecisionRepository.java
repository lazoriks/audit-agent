package com.lazoriks.auditagent.persistence;

import com.lazoriks.auditagent.domain.AuditResult;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Phase 2 - decision memory. Persists every audit outcome so the system has a
 * history (feeds the Phase 3 dashboard KPIs and any later analytics).
 */
@Repository
public class DecisionRepository {

    private final JdbcClient jdbc;

    public DecisionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void save(ExpenseClaim claim, AuditResult result) {
        jdbc.sql("""
                INSERT INTO audit_decision
                    (claim_id, employee_id, category, amount, decision, reasoning, flags)
                VALUES (:claimId, :employeeId, :category, :amount, :decision, :reasoning, :flags)
                ON CONFLICT (claim_id) DO UPDATE SET
                    decision = EXCLUDED.decision,
                    reasoning = EXCLUDED.reasoning,
                    flags = EXCLUDED.flags,
                    decided_at = now()
                """)
                .param("claimId", claim.claimId())
                .param("employeeId", claim.employeeId())
                .param("category", claim.category())
                .param("amount", BigDecimal.valueOf(claim.amount()))
                .param("decision", result.decision().name())
                .param("reasoning", result.reasoning())
                .param("flags", String.join(",", result.flags() == null ? List.of() : result.flags()))
                .update();
    }

    public List<DecisionRecord> recent(int limit) {
        return jdbc.sql("""
                SELECT claim_id, employee_id, category, amount, decision, reasoning, flags, decided_at
                FROM audit_decision ORDER BY decided_at DESC LIMIT :limit
                """)
                .param("limit", limit)
                .query(DecisionRecord.class)
                .list();
    }

    /** Counts per decision, e.g. {APPROVE=12, REJECT=3, ESCALATE=5}. */
    public Map<String, Long> countsByDecision() {
        return jdbc.sql("SELECT decision, count(*) AS c FROM audit_decision GROUP BY decision")
                .query((rs, n) -> Map.entry(rs.getString("decision"), rs.getLong("c")))
                .list().stream()
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
