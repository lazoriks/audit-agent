# AuditAgent

An **agentic AI assistant for expense auditing**, built in Java with Spring Boot and
Spring AI. Given an expense claim, the agent autonomously checks it against company
policy, the employee's budget, and historical claims, then decides **APPROVE**,
**REJECT**, or **ESCALATE** — escalating anything ambiguous to a human, and explaining
its reasoning for every decision.

It is a focused proof-of-concept in a domain I know well (I hold a Master's in Accounting
& Audit) and is the running case study for my Digital Transformation in Financial Services
coursework — the engineering and the business/change framing in one project.

## What makes it *agentic* (not just an LLM call)

The agent doesn't run hard-coded `if` rules. It is given a **goal**, a set of **tools**,
and loops — reason → call a tool → observe the result → reason again — until it can
return a structured decision. Spring AI drives the tool-calling loop; the model chooses
which tools to call and when.

```
ExpenseClaim ─▶ AuditAgent (ChatClient) ─▶ LLM
                     │  ▲                    │
                     ▼  └──── tool results ──┘
               AuditTools (@Tool)
                     │
               AuditDataStore  (in-memory → Postgres/pgvector on the roadmap)
                     │
                     ▼
        AuditResult { decision, reasoning, flags }
```

Tools available to the agent:

- `getPolicyRule(category)` — per-item limit and receipt requirement
- `getEmployee(employeeId)` — remaining monthly budget
- `findDuplicateClaims(employeeId, category, amount)` — possible duplicate submissions

Every tool call is logged, so each decision comes with a full, auditable **reasoning
trace** — the governance / explainability property that matters in regulated finance.

## Tech stack

- Java 21, Spring Boot 3.4
- Spring AI 1.0 (`ChatClient`, `@Tool` tool-calling, structured output)
- OpenAI `gpt-4o-mini` (swappable — Spring AI supports other providers)
- In-memory data store (PostgreSQL + pgvector planned — see roadmap)

## Prerequisites

- JDK 21+
- Maven 3.9+
- An OpenAI API key

## Run it

```bash
export OPENAI_API_KEY=sk-...

# Option A: run the sample use cases on startup and watch the agent reason
mvn spring-boot:run -Dspring-boot.run.profiles=demo

# Option B: start the HTTP service
mvn spring-boot:run
```

Then POST a claim:

```bash
curl -s http://localhost:8080/api/audit \
  -H 'Content-Type: application/json' \
  -d '{
        "claimId":"C-2002","employeeId":"E-001","category":"taxi","amount":120.0,
        "currency":"EUR","date":"2026-06-21","description":"Airport taxi","hasReceipt":true
      }'
```

Example response:

```json
{
  "decision": "REJECT",
  "reasoning": "The taxi policy limit is EUR 80 (getPolicyRule). The claim is EUR 120, which exceeds the per-item limit, so it breaches policy with no ambiguity.",
  "flags": ["over-limit"]
}
```

See **[USE_CASES.md](USE_CASES.md)** for the full set of scenarios (clean claim, over-limit,
duplicate, over-budget, unknown category, missing receipt) and their expected outcomes.

## Roadmap

- [x] **Phase 1 — MVP:** agent loop, three tools, APPROVE / REJECT / ESCALATE with reasoning.
- [x] **Phase 2 — memory + duplicates:** PostgreSQL + pgvector for similarity-based duplicate detection and decision history.
- [x] **Phase 3 — event-driven:** consume claims from Kafka; live KPI dashboard.
- [x] **Phase 4 — governance:** audit tools exposed over MCP; LLM-as-a-judge evaluation of decisions.

Phases 2–4 require Docker (Postgres + Kafka). See **[PHASES.md](PHASES.md)** for the full
stack run instructions, the dashboard, and the new endpoints.

## Design notes

- **Human-in-the-loop by default** — when uncertain, the agent escalates rather than guessing. Appropriate for a regulated, high-trust function.
- **No invented policy** — if a tool returns nothing, the category is treated as unknown and escalated; the model is instructed never to fabricate limits.
- **Explainable** — the structured `reasoning` field plus tool-call logs give a per-decision audit trail.

## Licence

MIT
