import { Component, inject, signal } from "@angular/core";
import { finalize } from "rxjs";
import { ApiService, errorMessage } from "../core/api.service";
import { DocumentJob } from "../core/models";
import { SessionService } from "../core/session.service";

@Component({
  templateUrl: "./documents.component.html",
})
export class DocumentsComponent {
  private readonly api = inject(ApiService);
  readonly session = inject(SessionService);
  readonly rows = signal<DocumentJob[]>([]);
  readonly error = signal("");
  readonly message = signal("");
  readonly busy = signal(false);

  constructor() {
    this.load();
  }

  load(): void {
    this.busy.set(true);
    this.api
      .documents()
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: (rows) => this.rows.set(rows),
        error: (error) => this.error.set(errorMessage(error)),
      });
  }

  process(job: DocumentJob, fail = false): void {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set("");
    this.api
      .processDocument(job.id, fail)
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: (updated) => {
          this.rows.update((rows) =>
            rows.map((row) => (row.id === updated.id ? updated : row)),
          );
          this.message.set(
            job.status === "Ready"
              ? "Replay ignored. No second document was created."
              : `Document is now ${updated.status}.`,
          );
        },
        error: (error) => this.error.set(errorMessage(error)),
      });
  }

  download(job: DocumentJob): void {
    this.error.set("");
    this.api.documentContent(job.id).subscribe({
      next: (content) => {
        const url = URL.createObjectURL(
          new Blob([content], { type: "text/plain" }),
        );
        const link = document.createElement("a");
        link.href = url;
        link.download = `${job.id}.txt`;
        link.click();
        setTimeout(() => URL.revokeObjectURL(url), 1000);
      },
      error: (error) => this.error.set(errorMessage(error)),
    });
  }
}
