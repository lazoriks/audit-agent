package com.lazoriks.auditagent.ingest;

import com.lazoriks.auditagent.domain.ExpenseClaim;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Publishes claims to the stream (used by the demo endpoint to feed the dashboard). */
@Component
public class ClaimProducer {

    private final KafkaTemplate<String, ExpenseClaim> kafka;
    private final String topic;

    public ClaimProducer(KafkaTemplate<String, ExpenseClaim> kafka,
                         @Value("${app.kafka.claims-topic}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    public void publish(ExpenseClaim claim) {
        kafka.send(topic, claim.claimId(), claim);
    }
}
