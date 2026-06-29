package com.lazoriks.auditagent.data;

import com.lazoriks.auditagent.domain.Employee;
import com.lazoriks.auditagent.domain.ExpenseClaim;
import com.lazoriks.auditagent.domain.PolicyRule;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * In-memory data store seeded with sample employees, expense policies and
 * historical claims. In a production system these would live in PostgreSQL
 * (with pgvector for similarity-based duplicate detection - see the roadmap).
 */
@Component
public class AuditDataStore {

    private final Map<String, Employee> employees = Map.of(
            "E-001", new Employee("E-001", "Aoife Byrne", "Sales", 800.0),
            "E-002", new Employee("E-002", "Tomasz Kowalski", "Engineering", 150.0),
            "E-003", new Employee("E-003", "Priya Nair", "Finance", 2000.0)
    );

    private final Map<String, PolicyRule> policies = Map.of(
            "meals",    new PolicyRule("meals", 50.0, true, "Per-person meal cap; receipt required."),
            "taxi",     new PolicyRule("taxi", 80.0, true, "Local transport; receipt required."),
            "hotel",    new PolicyRule("hotel", 250.0, true, "Per-night cap; receipt required."),
            "software", new PolicyRule("software", 500.0, true, "Tooling/subscriptions; receipt required."),
            "office",   new PolicyRule("office", 100.0, false, "Minor supplies; receipt optional under EUR 100.")
    );

    // Historical claims used by the duplicate-detection tool.
    private final List<ExpenseClaim> historicalClaims = List.of(
            new ExpenseClaim("C-1001", "E-001", "hotel", 220.0, "EUR", "2026-05-30",
                    "Hotel - Dublin client visit", true),
            new ExpenseClaim("C-1002", "E-002", "software", 49.0, "EUR", "2026-06-01",
                    "JetBrains subscription", true)
    );

    public Employee employee(String id) {
        return employees.get(id);
    }

    public PolicyRule policy(String category) {
        return category == null ? null : policies.get(category.toLowerCase());
    }

    public List<ExpenseClaim> historicalClaims() {
        return historicalClaims;
    }
}
