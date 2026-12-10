import { Injectable, signal } from "@angular/core";
import { Session } from "./models";

@Injectable({ providedIn: "root" })
export class SessionService {
  readonly current = signal<Session | null>(null);
  private authorization = "";

  setCredentials(username: string, password: string): void {
    this.authorization = `Basic ${btoa(`${username}:${password}`)}`;
  }

  header(): string {
    return this.authorization;
  }

  clear(): void {
    this.authorization = "";
    this.current.set(null);
  }
}
