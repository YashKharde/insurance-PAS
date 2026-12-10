# How the app works

**Angular → REST API → Spring service → JPA repository → H2 database**

| Part | Job |
| --- | --- |
| Angular component | Shows a page and handles its form |
| ApiService | Calls the backend |
| Controller | Reads HTTP requests and returns responses |
| Service | Checks rules and performs the work |
| Repository | Reads and writes database rows |
| Flyway | Applies numbered SQL changes at startup |

## Main flow

1. Create: save a draft; leave the policy alone.
2. Rate: calculate the premium using `BigDecimal`.
3. Issue: check access and policy version, then save all changes together.
4. Documents: process the saved job manually; retries are supported.

`@Transactional` makes issuance all-or-nothing.
`@Version` rejects a database write if another request changed the same row.
The displayed policy version (v1, v2) is separate from that database lock number.

## Tables

`policies`, `coverages`, `endorsements`, `policy_history`, `document_jobs`, `audit_records`.
Rows use foreign keys. History stores read-only JSON coverage snapshots.
Location, building and class IDs are flattened into coverage rows for this first slice.

## Limits

- H2 is a real file database, chosen for easy local startup. No Docker needed.
- Login uses two local training accounts. No JWT or identity provider yet.
- Search loads the small fixture book; CL-277 adds database paging.
- Rates are fictional. No taxes, fees, backdating or out-of-sequence changes.
- The policy screen shows the latest issued version, not a historical view for a chosen date.
- No cache, Kafka or separate services yet. No claim of production readiness.

The earlier hosted JavaScript demo is a separate reference. This Java app runs locally.
