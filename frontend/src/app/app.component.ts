import { Component, inject, signal } from "@angular/core";
import { FormBuilder, ReactiveFormsModule, Validators } from "@angular/forms";
import {
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet,
} from "@angular/router";
import { finalize } from "rxjs";
import { ApiService, errorMessage } from "./core/api.service";
import { SessionService } from "./core/session.service";

@Component({
  selector: "app-root",
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ReactiveFormsModule],
  templateUrl: "./app.component.html",
})
export class AppComponent {
  readonly session = inject(SessionService);
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  private readonly forms = inject(FormBuilder);

  readonly error = signal("");
  readonly busy = signal(false);
  readonly loginForm = this.forms.nonNullable.group({
    username: ["underwriter", Validators.required],
    password: ["training123", Validators.required],
  });

  signIn(): void {
    if (this.loginForm.invalid || this.busy()) return;
    this.busy.set(true);
    this.error.set("");
    const { username, password } = this.loginForm.getRawValue();
    this.session.setCredentials(username, password);
    this.api
      .session()
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: (session) => this.session.current.set(session),
        error: (error) => {
          this.session.clear();
          this.error.set(errorMessage(error));
        },
      });
  }

  signOut(): void {
    this.session.clear();
    void this.router.navigate(["/policies"]);
  }
}
