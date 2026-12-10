import { CurrencyPipe } from "@angular/common";
import { Component, inject, signal } from "@angular/core";
import { FormBuilder, ReactiveFormsModule, Validators } from "@angular/forms";
import { ActivatedRoute, Router, RouterLink } from "@angular/router";
import { finalize, forkJoin } from "rxjs";
import { ApiService, errorMessage } from "../core/api.service";
import { PolicyDetail, PolicyHistory } from "../core/models";
import { SessionService } from "../core/session.service";

@Component({
  imports: [CurrencyPipe, ReactiveFormsModule, RouterLink],
  templateUrl: "./policy-detail.component.html",
})
export class PolicyDetailComponent {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  private readonly id = inject(ActivatedRoute).snapshot.paramMap.get("id")!;
  readonly session = inject(SessionService);
  readonly detail = signal<PolicyDetail | null>(null);
  readonly history = signal<PolicyHistory[]>([]);
  readonly error = signal("");
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly tab = signal<"overview" | "coverages" | "history">("overview");
  readonly form = inject(FormBuilder).nonNullable.group({
    effectiveDate: [
      this.session.current()?.businessDate ?? "2026-12-10",
      Validators.required,
    ],
    newLimit: [
      200000,
      [Validators.required, Validators.min(10000), Validators.max(2000000)],
    ],
  });

  constructor() {
    forkJoin({
      detail: this.api.policy(this.id),
      history: this.api.history(this.id),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (result) => {
          this.detail.set(result.detail);
          this.history.set(result.history);
          const bpp = result.detail.coverages.find((row) => row.code === "BPP");
          this.form.controls.newLimit.setValue((bpp?.limit ?? 0) + 50000);
        },
        error: (error) => this.error.set(errorMessage(error)),
      });
  }

  createDraft(): void {
    const detail = this.detail();
    if (!detail || this.form.invalid || this.saving()) return;
    this.saving.set(true);
    this.error.set("");
    this.api
      .createEndorsement(this.id, {
        ...this.form.getRawValue(),
        basePolicyVersion: detail.policy.businessVersion,
      })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (endorsement) =>
          void this.router.navigate(["/endorsements", endorsement.id]),
        error: (error) => this.error.set(errorMessage(error)),
      });
  }
}
