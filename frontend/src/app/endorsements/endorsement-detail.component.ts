import { CurrencyPipe } from "@angular/common";
import { Component, inject, signal } from "@angular/core";
import { ActivatedRoute, RouterLink } from "@angular/router";
import { finalize, Observable } from "rxjs";
import { ApiService, errorMessage } from "../core/api.service";
import { Endorsement } from "../core/models";
import { SessionService } from "../core/session.service";

@Component({
  imports: [CurrencyPipe, RouterLink],
  templateUrl: "./endorsement-detail.component.html",
})
export class EndorsementDetailComponent {
  private readonly api = inject(ApiService);
  private readonly id = inject(ActivatedRoute).snapshot.paramMap.get("id")!;
  readonly session = inject(SessionService);
  readonly row = signal<Endorsement | null>(null);
  readonly busy = signal(false);
  readonly error = signal("");
  readonly message = signal("");

  constructor() {
    this.run(this.api.endorsement(this.id));
  }

  rate(): void {
    this.run(
      this.api.rate(this.id),
      "Rating saved. Review the amounts before issuing.",
    );
  }

  issue(): void {
    this.run(
      this.api.issue(this.id),
      "Issued. The previous policy version and document job are saved.",
    );
  }

  simulateConflict(): void {
    const row = this.row();
    if (!row || this.busy()) return;
    this.busy.set(true);
    this.error.set("");
    this.api
      .competingUpdate(row.policyId)
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: (policy) =>
          this.message.set(
            `Policy is now v${policy.businessVersion}. This draft expects v${row.basePolicyVersion}. Try issuing it.`,
          ),
        error: (error) => this.error.set(errorMessage(error)),
      });
  }

  private run(request: Observable<Endorsement>, message = ""): void {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set("");
    this.message.set("");
    request.pipe(finalize(() => this.busy.set(false))).subscribe({
      next: (row) => {
        this.row.set(row);
        this.message.set(message);
      },
      error: (error) => this.error.set(errorMessage(error)),
    });
  }
}
