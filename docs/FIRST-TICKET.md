# Your first ticket: CL-241

**Request:** Operations needs a reason and note for every endorsement.

## Rules

- Reason: Customer request, Exposure correction or Renewal alignment.
- Note: 20–500 characters after trimming spaces.
- Check both fields in Angular and Java.
- Save them in the database and display them on endorsement details.
- Invalid requests return 400 and save nothing.

## Work plan

1. Create branch `feature/CL-241-endorsement-reason`.
2. Add a new SQL migration for the fields. Decide how old rows should display.
3. Update the entity, request/response DTOs and service.
4. Update the Angular form and details page.
5. Test valid input, missing reason, and note lengths 19/20/500/501.
6. Open a PR with a short description, screenshots and test results.

**Do not add:** approvals, microservices or editing an issued endorsement.

**Ask in refinement:** Should old endorsements display “Not captured”? Is the note visible to agents?
Proposed answers for this exercise: yes to both. Record that assumption in your PR.

The full backlog is in the app under **Sprint backlog**.
