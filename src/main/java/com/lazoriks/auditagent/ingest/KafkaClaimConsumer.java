package com.lazoriks.auditagent.ingest;

import com.lazoriks.auditagent.agent.AuditAgent;
import com.lazoriks.auditagent.domain.AuditResult;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Phase 3 - event-driven ingestion. Claims arrive as events on the
 * "expense-claims" topic; each is audited by the agent and the decision is stored.
 */
@Component
public class KafkaClaimConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaClaimConsumer.class);
    private final AuditAgent agent;

    public KafkaClaimConsumer(AuditAgent agent) {
        this.agent = agent;
    }

    @KafkaListener(topics = "${app.kafka.claims-topic}", groupId = "audit-agent")
    public void onClaim(ExpenseClaim claim) {
        AuditResult result = agent.audit(claim);
        log.info("[kafka] {} -> {} {}", claim.claimId(), result.decision(), result.flags());
    }
}
