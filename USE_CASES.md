# Use cases

Each scenario is a real expense claim the agent reasons about. The agent is **not**
given the answer — it calls tools (policy, budget, duplicates), reasons over the
results, and returns `APPROVE`, `REJECT`, or `ESCALATE` with a written justification.

The seeded data lives in `AuditDataStore`:

**Employees**

| id | name | department | budget remaining |
|------|------------------|-------------|-----------------|
| E-001 | Aoife Byrne | Sales | EUR 800 |
| E-002 | Tomasz Kowalski | Engineering | EUR 150 |
| E-003 | Priya Nair | Finance | EUR 2000 |

**Policy (per-item limit / receipt required)**

| category | limit | receipt |
|----------|-------|---------|
| meals | 50 | yes |
| taxi | 80 | yes |
| hotel | 250 | yes |
| software | 500 | yes |
| office | 100 | no |

**Historical claims** (for duplicate detection): `C-1001` E-001 hotel 220, `C-1002` E-002 software 49.

---

## UC-1 — Clean claim (expected: APPROVE)

Within policy, within budget, receipt present, no duplicate.

```json
{ "claimId":"C-2001","employeeId":"E-001","category":"meals","amount":32.0,
  "currency":"EUR","date":"2026-06-20","description":"Client lunch","hasReceipt":true }
```

Agent should call `getPolicyRule(meals)`, `getEmployee(E-001)`, `findDuplicateClaims(...)`,
then **APPROVE** (32 < 50 limit, receipt present, within 800 budget, no duplicate).

## UC-2 — Over the per-item limit (expected: REJECT)

```json
{ "claimId":"C-2002","employeeId":"E-001","category":"taxi","amount":120.0,
  "currency":"EUR","date":"2026-06-21","description":"Airport taxi","hasReceipt":true }
```

`taxi` limit is 80; 120 clearly breaches it with no ambiguity → **REJECT**, flag `over-limit`.

## UC-3 — Possible duplicate (expected: ESCALATE)

Matches historical `C-1002` (E-002, software, 49).

```json
{ "claimId":"C-2003","employeeId":"E-002","category":"software","amount":49.0,
  "currency":"EUR","date":"2026-06-22","description":"JetBrains subscription","hasReceipt":true }
```

Within limit and budget, but `findDuplicateClaims` returns `[C-1002]` → **ESCALATE**,
flag `possible-duplicate`. (Human decides — it might be a legitimate monthly renewal.)

## UC-4 — Exceeds remaining budget (expected: ESCALATE)

```json
{ "claimId":"C-2004","employeeId":"E-002","category":"hotel","amount":240.0,
  "currency":"EUR","date":"2026-06-22","description":"Conference hotel","hasReceipt":true }
```

Within the 250 hotel limit, but E-002 has only EUR 150 budget remaining → **ESCALATE**,
flag `over-budget`.

## UC-5 — Unknown category (expected: ESCALATE)

```json
{ "claimId":"C-2005","employeeId":"E-001","category":"wellness","amount":60.0,
  "currency":"EUR","date":"2026-06-23","description":"Gym membership","hasReceipt":true }
```

`getPolicyRule(wellness)` returns nothing → category unknown → **ESCALATE**,
flag `unknown-category`. (The agent must not invent a limit.)

## UC-6 — Missing required receipt (expected: REJECT or ESCALATE)

```json
{ "claimId":"C-2006","employeeId":"E-003","category":"meals","amount":18.0,
  "currency":"EUR","date":"2026-06-23","description":"Coffee with client","hasReceipt":false }
```

`meals` requires a receipt; none present. Within limit/budget otherwise, so the agent
should **REJECT** (clear policy breach) or **ESCALATE** if it judges it borderline — the
reasoning trace should make the choice explicit.

---

### Why these double as coursework exhibits

The decision + reasoning trace for each case is a ready-made figure for the Digital
Transformation diploma: UC-2/UC-3/UC-4 illustrate **risk management & governance**,
the trace itself is the **explainability / KPI** evidence, and the APPROVE/ESCALATE split
feeds the **benefit-realisation** metrics (auto-resolved % vs escalation rate).
