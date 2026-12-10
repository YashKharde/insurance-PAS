export interface Story {
  id: string;
  title: string;
  points: number;
  status: "Ready" | "Waiting for platform setup";
  request: string;
  acceptance: string[];
  files: string;
  tests: string;
  setup: string;
  outOfScope: string;
}

export const stories: Story[] = [
  {
    id: "CL-241",
    title: "Capture the reason for an endorsement",
    points: 3,
    status: "Ready",
    request:
      "Operations needs to know why a customer changed coverage. Add a reason and a short note when creating a draft.",
    acceptance: [
      "Reason must be Customer request, Exposure correction or Renewal alignment.",
      "Trim the note. Require 20–500 characters in both the form and API.",
      "Save both fields in the database and show them on endorsement details after signing in again.",
      "Show field errors beside the inputs. An invalid request returns 400 and creates no draft.",
    ],
    files:
      "policy-detail.component.*, ApiDtos, Endorsement, EndorsementService; add a new Flyway migration.",
    tests:
      "Blank reason; note lengths 19, 20, 500, 501; whitespace; direct invalid API request; reload.",
    setup:
      "Already provided: Angular forms, create API, database and validation handler.",
    outOfScope:
      "No approval process, new service or editing issued endorsements.",
  },
  {
    id: "CL-248",
    title: "Choose the building whose BPP limit changes",
    points: 5,
    status: "Ready",
    request:
      "An underwriter needs to change the warehouse limit on Northline, without changing its manufacturing building.",
    acceptance: [
      "Let the user choose a location and building, then show its BPP limit.",
      "Send coverageId with the draft request. The API checks that it belongs to this policy and is BPP.",
      "Issuance changes only that coverage. The old history stays unchanged.",
      "Reject another policy’s coverage ID and keep all records unchanged.",
    ],
    files:
      "policy-detail.component.*, CreateEndorsementRequest, EndorsementService.create.",
    tests:
      "Northline location 02/building 01; repeated building numbers; unknown ID; another policy’s ID.",
    setup:
      "Already provided: stable coverage IDs and database-backed issuance.",
    outOfScope: "No new building creation or additional coverage types.",
  },
  {
    id: "CL-252",
    title: "Review and rebase a stale endorsement",
    points: 5,
    status: "Ready",
    request:
      "An underwriter sees a conflict after another user updates the policy. Help them review and safely continue.",
    acceptance: [
      "Show original, latest and proposed limits after a 409 response.",
      "Add an explicit Rebase action with the latest expected version.",
      "Rebase updates the draft’s base version and old limit, clears rating, and returns it to Draft.",
      "If the policy changed again, return 409. Never overwrite the policy during rebase.",
    ],
    files:
      "endorsement-detail.component.*, EndorsementController, EndorsementService.",
    tests:
      "Use Simulate competing update; re-rate after rebase; second conflict; issued endorsement rejected.",
    setup:
      "Already provided: optimistic locking, conflict errors and a training conflict action.",
    outOfScope: "No automatic merge, blind retry or architecture changes.",
  },
  {
    id: "CL-259",
    title: "Sort coverage totals for document review",
    points: 2,
    status: "Ready",
    request:
      "Operations wants totals in location order, so location 2 appears before location 10.",
    acceptance: [
      "Sort numeric location numbers first, then coverage code and coverage type.",
      "Keep different locations and on/off-premises totals separate.",
      "Preserve decimal amounts exactly, including zero. Keep the existing API shape.",
    ],
    files: "PolicyService.aggregate; add focused Java tests.",
    tests:
      "Locations 2 and 10; repeated AR amounts; distinct types; decimals; zero; empty list.",
    setup: "Already provided: Java aggregation and BigDecimal.",
    outOfScope:
      "No rating or schema changes. Coverage amounts are non-null in this database.",
  },
  {
    id: "CL-277",
    title: "Add paged policy search",
    points: 5,
    status: "Ready",
    request:
      "The book of business is growing. Load one page instead of reading every policy for each search.",
    acceptance: [
      "API supports page and size; default size 20, maximum 100. Invalid values return 400.",
      "Filter by query, product and agency access in the database. Sort by policy number.",
      "Return content and totalElements. Add Next/Previous and an empty state.",
      "Debounce typing by 300 ms and use switchMap. Old responses must not replace new results.",
    ],
    files:
      "PolicyRepository, PolicyService.search, ApiService, policy-list.component.*.",
    tests:
      "Last page; no results; invalid size; fast typing; agent cannot see other agencies.",
    setup: "Already provided: API client, DTOs and access rules.",
    outOfScope: "No search engine, fuzzy matching or caching.",
  },
  {
    id: "CL-281",
    title: "Add a document status filter",
    points: 3,
    status: "Ready",
    request:
      "Support wants to see failed jobs first without scanning the whole document queue.",
    acceptance: [
      "Add All, Queued, Failed and Ready filters to the UI and API.",
      "Apply policy access before returning results. Reject an unsupported status with 400.",
      "After Retry succeeds, remove the job from the Failed view and show a success message.",
      "Show loading, empty and API-error states.",
    ],
    files:
      "DocumentsComponent, DocumentController, DocumentRepository, DocumentService.",
    tests:
      "Seeded failure; successful retry; empty result; agent scope; invalid status.",
    setup: "Already provided: persisted jobs, retry API and permissions.",
    outOfScope: "No Kafka, automatic retry scheduler or PDF generation.",
  },
  {
    id: "CL-301",
    title: "Cache coverage reference data",
    points: 3,
    status: "Waiting for platform setup",
    request:
      "The coverage picker repeatedly loads the same product reference data. Use the team’s cache for this read.",
    acceptance: [
      "Use the agreed key containing product and reference-data version.",
      "Use the provided TTL. A second identical lookup avoids the repository call.",
      "An approved reference-data update clears the matching entry.",
      "Use the supplied fallback when cache is unavailable. Never cache policy data or user permissions.",
    ],
    files:
      "CoverageReferenceService and its tests, added by platform task PLAT-01.",
    tests:
      "Cache hit/miss; product keys separate; invalidation; cache outage fallback.",
    setup:
      "I handle PLAT-01: Redis setup, reference-data API, cache configuration, key/TTL rules and fallback design.",
    outOfScope:
      "You do not design Redis deployment or a distributed caching strategy.",
  },
  {
    id: "CL-310",
    title: "Map issued events into document jobs",
    points: 5,
    status: "Waiting for platform setup",
    request:
      "A policy-issued event should create a document request with the correct policy version and coverages.",
    acceptance: [
      "Map the agreed event fields into the existing document request.",
      "Validate required fields; send invalid events to the provided error handler.",
      "Use the provided event-ID deduplication helper. A duplicate creates no extra job.",
      "Log event ID and policy ID without logging the customer payload.",
    ],
    files:
      "IssuedEventMapper and DocumentRequestHandler, added by platform task PLAT-02.",
    tests:
      "Valid BOP/CPP event; missing version; duplicate event; mapping failure.",
    setup:
      "I handle PLAT-02: Kafka, event schema, transactional outbox, publisher, retry/DLT setup and test harness.",
    outOfScope:
      "You do not design delivery guarantees, broker topology or outbox architecture.",
  },
  {
    id: "CL-320",
    title: "Handle document-service failures in the workbench",
    points: 3,
    status: "Waiting for platform setup",
    request:
      "After the document service is separated, support needs a clear message when it is temporarily unavailable.",
    acceptance: [
      "Map the supplied timeout/unavailable response to a useful UI message.",
      "Retry the read on user request without creating a second document job.",
      "Keep policy search usable while document status is unavailable.",
      "Keep internal hostnames and stack traces out of UI messages.",
    ],
    files:
      "DocumentApiClient adapter and DocumentsComponent, after platform task PLAT-03.",
    tests: "Success, timeout, unavailable, recovery, no duplicate POST.",
    setup:
      "I handle PLAT-03: service boundary, extraction, separate database, API contract and local startup.",
    outOfScope:
      "You do not design service discovery, gateways, distributed transactions or deployment.",
  },
];
