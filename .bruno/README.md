# CostFlow E2E tests (Bruno)

Bruno collection for end-to-end testing of the CostFlow REST API, derived from
`src/main/resources/static/openapi.yaml` (CostFlow API v1.0.0).

## Target environments

| Environment | Base URL |
| ----------- | -------- |
| Production  | `https://costflow-latest.onrender.com` |
| Local       | `http://localhost:8080` |

Environments live in `environments/*.bru` and expose the `baseUrl` variable.

## Running

On the CLI:

```sh
cd api-tests
npx @usebruno/cli run --env Production
```

(In PowerShell on Windows, invoke it via `cmd /c "npx @usebruno/cli run --env Production"`
if script execution is disabled.)

In the Bruno app: open this `api-tests` folder, pick the **Production**
environment and run the collection.

> **Note:** the Render free tier cold-starts the backend, so the very first
> request can take ~30-60s. If requests time out, send a single GET to
> `{{baseUrl}}/api/v1/expenses` first, then re-run the collection.

## What is covered

The collection exercises every endpoint in the OpenAPI spec — 40 requests,
84 test assertions:

**expenses/**
- Full CRUD happy path: create (201) → get (200) → list + filters (200) →
  update (200) → delete (204) → get deleted (404). The created `id` is passed
  between requests via the runtime variable `expenseId`.
- Validation and errors: zero amount, empty description, invalid category,
  future date, missing fields, malformed JSON body (all 400 with a `message`
  body), unknown id (404), invalid UUID path param (400), reversed date range
  and unparseable date filter (400).

**incomes/**
- Mirrors the expense tests with `source` instead of `category`
  (variable `incomeId`).

**summary/**
- Creates fixture expense/income in January 2020, then checks `GET
  /api/v1/summary` (with and without date filters): `totalIncome`,
  `totalExpenses` and `balance` are numbers, `balance = totalIncome -
  totalExpenses`, the fixture expense shows up in `categoryTotals`, and the
  fixture income shows up in `sourceTotals`.
- Reversed date range → 400.
- Fixture entries are deleted afterwards (204).

## Notes on design

Because the Production API is a shared instance with a persistent database,
the tests assert against the records they create themselves (tracked via
runtime variables) rather than exact global totals, and they clean up all
created data at the end. Fixed dates in the past (e.g. 2026-11-01) are used
because the API rejects future dates.
