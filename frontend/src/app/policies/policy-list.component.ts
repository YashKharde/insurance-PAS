import { CurrencyPipe } from "@angular/common";
import { Component, inject, signal } from "@angular/core";
import { FormBuilder, ReactiveFormsModule } from "@angular/forms";
import { RouterLink } from "@angular/router";
import { finalize } from "rxjs";
import { ApiService, errorMessage } from "../core/api.service";
import { PolicySummary } from "../core/models";

@Component({
  imports: [CurrencyPipe, ReactiveFormsModule, RouterLink],
  templateUrl: "./policy-list.component.html",
})
export class PolicyListComponent {
  private readonly api = inject(ApiService);
  readonly rows = signal<PolicySummary[]>([]);
  readonly loading = signal(false);
  readonly error = signal("");
  readonly filters = inject(FormBuilder).nonNullable.group({
    query: [""],
    product: [""],
  });

  constructor() {
    this.search();
  }

  search(): void {
    this.loading.set(true);
    this.error.set("");
    const { query, product } = this.filters.getRawValue();
    this.api
      .policies(query, product)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (rows) => this.rows.set(rows),
        error: (error) => this.error.set(errorMessage(error)),
      });
  }

  annualPremium(): number {
    return this.rows()
      .filter((row) => row.status === "Active")
      .reduce((total, row) => total + row.annualPremium, 0);
  }
}
