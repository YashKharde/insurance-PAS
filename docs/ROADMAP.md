# Later work and ownership

You take feature tickets. I provide the larger platform setup first.

| Phase | I handle | Your ticket |
| --- | --- | --- |
| Now | Angular, Spring, H2 and tests are ready | CL-241 reason/note; CL-248 building selection |
| Now | Version checks and API errors are ready | CL-252 conflict review; CL-259 sorting |
| Now | Search and document APIs are ready | CL-277 paging; CL-281 document filters |
| PLAT-01 | Redis, reference API, keys, TTL and fallback rules | CL-301 cache reference lookups and test them |
| PLAT-02 | Kafka, event contract, outbox, retries and test setup | CL-310 event mapping, validation and duplicate tests |
| PLAT-03 | Extract document service, database ownership and API client | CL-320 handle service errors in the UI |

Later tickets stay blocked until their platform setup is done.
You are not expected to design distributed transactions, broker topology or deployment.

For each ticket: clarify → code → test → PR review → QA.
These are fictional team assignments for practice, not work experience claims.
