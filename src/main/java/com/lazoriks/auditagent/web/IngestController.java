package com.lazoriks.auditagent.web;

import com.lazoriks.auditagent.domain.ExpenseClaim;
import com.lazoriks.auditagent.ingest.ClaimProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Phase 3 - publish a claim onto the Kafka stream (it will be audited asynchronously). */
@RestController
@RequestMapping("/api/ingest")
public class IngestController {

    private final ClaimProducer producer;

    public IngestController(ClaimProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public ResponseEntity<String> ingest(@RequestBody ExpenseClaim claim) {
        producer.publish(claim);
        return ResponseEntity.accepted().body("queued " + claim.claimId());
    }
}
