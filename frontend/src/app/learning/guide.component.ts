import { Component } from "@angular/core";
import { RouterLink } from "@angular/router";

@Component({
  imports: [RouterLink],
  template: `
    <p class="eyebrow">TEAM ONBOARDING</p>
    <h1>Understand the project</h1>
    <p class="muted">
      One business flow, built end to end. No microservices yet.
    </p>
    <div class="grid">
      <div>
        <section class="card">
          <h2>Try the workflow</h2>
          <ol>
            <li>
              Open Cedar & Stone Bakery from
              <a routerLink="/policies">Policies</a>.
            </li>
            <li>Look at its coverage rows and location totals.</li>
            <li>
              Create a draft with a different BPP limit. The policy stays
              unchanged.
            </li>
            <li>
              Rate it, review the premium, and issue it as an underwriter.
            </li>
            <li>Open policy history. The old limits should still be there.</li>
            <li>Open Documents. Simulate a failure, retry, then replay.</li>
            <li>Sign out and return. Your records stay in the database.</li>
          </ol>
        </section>
        <section class="card">
          <h2>Follow one request</h2>
          <div class="steps">
            <span>Angular form</span><span>HttpClient</span
            ><span>REST controller</span><span>Service</span
            ><span>JPA / H2</span>
          </div>
          <p>
            The component handles the screen. The controller handles HTTP. The
            service checks business rules. The repository reads and writes the
            database.
          </p>
          <p>
            Issuance saves the previous policy, new limits, status, audit and
            document job together. A failed write rolls everything back.
          </p>
        </section>
      </div>
      <div>
        <section class="card">
          <h2>What is real?</h2>
          <p>
            Angular forms and routing, Spring APIs, database saves, role checks,
            agency access, transactions and optimistic locking.
          </p>
          <h3>What is simplified?</h3>
          <p>
            Fictional accounts, a fixed business date, a simple rate and manual
            text-document processing. Login uses local training users.
          </p>
          <h3>What comes later?</h3>
          <p>
            Cache, Kafka and microservices. I provide their architecture and
            setup; you take smaller feature tickets.
          </p>
        </section>
        <section class="card">
          <h2>First ticket</h2>
          <p>
            CL-241 adds an endorsement reason and note across Angular, Java and
            SQL.
          </p>
          <a class="button primary" routerLink="/backlog"
            >Open sprint backlog</a
          >
        </section>
      </div>
    </div>
    <section class="card">
      <h2>Useful terms</h2>
      <p>
        <b>BOP:</b> businessowners policy. <b>CPP:</b> commercial package
        policy. <b>BPP:</b> business personal property. <b>AR:</b> accounts
        receivable.
      </p>
      <p>
        A coverage limit is the insured amount. A premium is the price of
        insurance. An endorsement changes a policy during its term.
      </p>
    </section>
  `,
})
export class GuideComponent {}
