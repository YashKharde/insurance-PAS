import { DatePipe } from "@angular/common";
import { Component, inject, signal } from "@angular/core";
import { finalize } from "rxjs";
import { ApiService, errorMessage } from "../core/api.service";
import { AuditRecord } from "../core/models";

@Component({
  imports: [DatePipe],
  template: `
    <p class="eyebrow">TRACEABILITY</p>
    <h1>Audit trail</h1>
    <p class="muted">Actions saved with the signed-in user and time.</p>
    @if (loading()) {
      <p role="status">Loading audit records…</p>
    }
    @if (error()) {
      <p class="error" role="alert">{{ error() }}</p>
    }
    <section class="card timeline">
      @for (row of rows(); track row.id) {
        <article>
          <h3>{{ row.action }}</h3>
          <p>{{ row.policyId }} · {{ row.detail }}</p>
          <small>{{ row.actor }} · {{ row.createdAt | date: "medium" }}</small>
        </article>
      } @empty {
        @if (!loading() && !error()) {
          <p>No activity for your policies yet.</p>
        }
      }
    </section>
  `,
})
export class AuditComponent {
  readonly rows = signal<AuditRecord[]>([]);
  readonly loading = signal(true);
  readonly error = signal("");

  constructor() {
    inject(ApiService)
      .audit()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (rows) => this.rows.set(rows),
        error: (error) => this.error.set(errorMessage(error)),
      });
  }
}
