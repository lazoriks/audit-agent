package com.lazoriks.auditagent.demo;

import com.lazoriks.auditagent.agent.AuditAgent;
import com.lazoriks.auditagent.domain.AuditResult;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import com.lazoriks.auditagent.judge.DecisionJudge;
import com.lazoriks.auditagent.judge.JudgeVerdict;
import com.lazoriks.auditagent.metrics.AuditMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Runs the sample use cases on startup when the "demo" profile is active:
 *   mvn spring-boot:run -Dspring-boot.run.profiles=demo
 * Prints the agent decision AND the LLM-as-a-judge verdict for each.
 */
@Profile("demo")
@Component
public class DemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoRunner.class);
    private final AuditAgent agent;
    private final DecisionJudge judge;
    private final AuditMetrics metrics;

    public DemoRunner(AuditAgent agent, DecisionJudge judge, AuditMetrics metrics) {
        this.agent = agent;
        this.judge = judge;
        this.metrics = metrics;
    }

    @Override
    public void run(String... args) {
        List<ExpenseClaim> samples = List.of(
                new ExpenseClaim("C-2001", "E-001", "meals", 32.0, "EUR", "2026-06-20", "Client lunch", true),
                new ExpenseClaim("C-2002", "E-001", "taxi", 120.0, "EUR", "2026-06-21", "Airport taxi", true),
                new ExpenseClaim("C-2003", "E-002", "software", 49.0, "EUR", "2026-06-22", "JetBrains subscription", true),
                new ExpenseClaim("C-2004", "E-002", "hotel", 240.0, "EUR", "2026-06-22", "Conference hotel", true),
                new ExpenseClaim("C-2005", "E-001", "wellness", 60.0, "EUR", "2026-06-23", "Gym membership", true)
        );

        for (ExpenseClaim claim : samples) {
            AuditResult result = agent.audit(claim);
            metrics.record(claim.claimId(), result);
            JudgeVerdict verdict = judge.judge(claim, result);
            log.info("\n=== {} ({}) ===\nDECISION: {}\nFLAGS: {}\nREASONING: {}\nJUDGE: score={} sound={} - {}\n",
                    claim.claimId(), claim.description(),
                    result.decision(), result.flags(), result.reasoning(),
                    verdict.score(), verdict.soundReasoning(), verdict.critique());
        }
    }
}
