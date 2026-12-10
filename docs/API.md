# Main API routes

All `/api` requests require the training login.

| Method | Route | Purpose |
| --- | --- | --- |
| GET | /api/session | Current user and business date |
| GET | /api/policies?query=&product= | Search accessible policies |
| GET | /api/policies/{id} | Details and coverage totals |
| GET | /api/policies/{id}/history | Previous issued versions |
| POST | /api/policies/{id}/endorsements | Create a draft |
| GET | /api/endorsements | List accessible endorsements |
| GET | /api/endorsements/{id} | Read one endorsement |
| POST | /api/endorsements/{id}/rate | Calculate premium |
| POST | /api/endorsements/{id}/issue | Issue as an underwriter |
| GET | /api/documents | List document jobs |
| POST | /api/documents/{id}/process | Process, retry or replay |
| GET | /api/documents/{id}/content | Download a ready summary |
| GET | /api/audit | Activity for accessible policies |

Create draft body:

```json
{
  "effectiveDate": "2026-12-10",
  "newLimit": 200000,
  "basePolicyVersion": 1
}
```

Process document body: `{ "simulateFailure": false }`.

Training-only conflict action: `POST /api/policies/{id}/training/competing-update`.
It saves a snapshot and advances the policy version. It requires an underwriter.

Errors: **400** invalid input, **401** sign-in needed, **403** no access,
**404** missing record, **409** stale version or wrong state.

Error body contains `code`, `message` and `fieldErrors`.
