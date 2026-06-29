# Phases

Phase 1 is the in-memory MVP (see `README.md`). Phases 2–4 add infrastructure and
require Docker.

## Running the full stack

```bash
export OPENAI_API_KEY=sk-...
docker compose up -d          # Postgres+pgvector on :5432, Kafka on :9092
mvn spring-boot:run
```

Open the dashboard at **http://localhost:8080** and push claims through the stream:

```bash
curl -s http://localhost:8080/api/ingest \
  -H 'Content-Type: application/json' \
  -d '{"claimId":"C-3001","employeeId":"E-002","category":"taxi","amount":120.0,
       "currency":"EUR","date":"2026-06-26","description":"Uber to the airport","hasReceipt":true}'
```

The claim is consumed from Kafka, audited by the agent, stored, and appears on the
dashboard within a few seconds.

---

## Phase 2 — memory + semantic duplicate detection

- **`vector/ClaimIndexer`** embeds each processed claim and stores it in **pgvector**.
  Duplicate detection is now *semantic*: `findSimilarClaims` matches by meaning, so
  "Uber to the airport" matches a prior "Taxi – airport transfer" that exact string
  matching would miss.
- **`persistence/DecisionRepository`** (JdbcClient) persists every decision to the
  `audit_decision` table — the agent's memory and the source of the dashboard KPIs.
- `AuditAgent` now persists and indexes each claim after deciding.
- `AuditTools.findSimilarClaims` replaces the old exact-match tool.

Threshold and `topK` are set in `ClaimIndexer` (0.82 / 3) — tune for precision vs recall.

## Phase 3 — event-driven ingestion + dashboard

- **`ingest/KafkaClaimConsumer`** listens on the `expense-claims` topic and audits each
  claim asynchronously — the production-style entry point (vs the synchronous REST one).
- **`ingest/ClaimProducer`** + **`web/IngestController`** publish claims to the stream.
- **`web/MetricsController`** exposes `/api/metrics` (counts, escalation rate) and
  `/api/decisions` (recent).
- **`static/index.html`** is a zero-dependency dashboard that polls those endpoints and
  shows live KPI cards + a decisions table.

New endpoints: `POST /api/ingest`, `GET /api/metrics`, `GET /api/decisions`.

## Phase 4 — MCP server + LLM-as-a-judge

- **`mcp/McpToolConfig`** exposes the audit tools over the **Model Context Protocol**, so
  an external MCP client (e.g. Claude Desktop) or another agent can call
  `getPolicyRule` / `getEmployee` / `findSimilarClaims` — the same tools the in-process
  agent uses.
- **`eval/JudgeService`** is an independent "judge" model that scores the agent's
  decision and reasoning (agree? 1–5? what's missing?) without seeing the tools. This is
  an automated quality signal to run alongside a human-labelled baseline.
- **`web/EvaluateController`** — `POST /api/audit/evaluate` audits a claim and returns
  both the decision and the judge's verdict.

This closes the governance loop: human-in-the-loop for live decisions, plus automated
evaluation for monitoring decision quality over time.

---

### Notes

- Spring AI evolves quickly — if an artifact id or property doesn't resolve, check the
  current names on start.spring.io / the Spring AI reference for your 1.0.x version.
- Embedding dimensions in `application.yml` (1536) must match the embedding model
  (`text-embedding-3-small`). Change both together if you switch models.
