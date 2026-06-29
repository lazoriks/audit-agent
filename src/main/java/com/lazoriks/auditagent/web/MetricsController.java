package com.lazoriks.auditagent.web;

import com.lazoriks.auditagent.persistence.DecisionRecord;
import com.lazoriks.auditagent.persistence.DecisionRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Phase 3 - KPIs and recent decisions for the dashboard. */
@RestController
@RequestMapping("/api")
public class MetricsController {

    private final DecisionRepository decisions;

    public MetricsController(DecisionRepository decisions) {
        this.decisions = decisions;
    }

    @GetMapping("/metrics")
    public Map<String, Object> metrics() {
        Map<String, Long> c = decisions.countsByDecision();
        long approve = c.getOrDefault("APPROVE", 0L);
        long reject = c.getOrDefault("REJECT", 0L);
        long escalate = c.getOrDefault("ESCALATE", 0L);
        long total = approve + reject + escalate;
        return Map.of("total", total, "approve", approve, "reject", reject, "escalate", escalate);
    }

    @GetMapping("/decisions")
    public List<DecisionRecord> decisions() {
        return decisions.recent(20);
    }
}
