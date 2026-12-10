import { CurrencyPipe } from "@angular/common";
import { Component, inject, signal } from "@angular/core";
import { RouterLink } from "@angular/router";
import { finalize } from "rxjs";
import { ApiService, errorMessage } from "../core/api.service";
import { Endorsement } from "../core/models";

@Component({
  imports: [CurrencyPipe, RouterLink],
  template: `
    <p class="eyebrow">POLICY SERVICING</p>
    <h1>Endorsements</h1>
    <p class="muted">
      Draft → Rated → Issued. Every change is saved by the API.
    </p>
    @if (loading()) {
      <p role="status">Loading endorsements…</p>
    }
    @if (error()) {
      <p class="error" role="alert">{{ error() }}</p>
    }
    <section class="card">
      <div class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>Policy / endorsement</th>
              <th>Effective date</th>
              <th>Status</th>
              <th>Term adjustment</th>
            </tr>
          </thead>
          <tbody>
            @for (row of rows(); track row.id) {
              <tr>
                <td>
                  <a [routerLink]="['/endorsements', row.id]">{{
                    row.policyId
                  }}</a
                  ><small class="identifier">{{ row.id }}</small>
                </td>
                <td>{{ row.effectiveDate }}</td>
                <td>
                  <span class="pill">{{ row.status }}</span>
                </td>
                <td>
                  {{
                    row.status === "Draft"
                      ? "Not rated"
                      : (row.termDelta | currency)
                  }}
                </td>
              </tr>
            } @empty {
              @if (!loading() && !error()) {
                <tr>
                  <td colspan="4">
                    No endorsements yet.
                    <a routerLink="/policies">Open a policy to begin.</a>
                  </td>
                </tr>
              }
            }
          </tbody>
        </table>
      </div>
    </section>
  `,
})
export class EndorsementListComponent {
  readonly rows = signal<Endorsement[]>([]);
  readonly error = signal("");
  readonly loading = signal(true);

  constructor() {
    inject(ApiService)
      .endorsements()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (rows) => this.rows.set(rows),
        error: (error) => this.error.set(errorMessage(error)),
      });
  }
}
