import { inject, Injectable } from "@angular/core";
import { HttpClient, HttpErrorResponse } from "@angular/common/http";
import {
  AuditRecord,
  CreateEndorsement,
  DocumentJob,
  Endorsement,
  PolicyDetail,
  PolicyHistory,
  PolicySummary,
  Session,
} from "./models";

@Injectable({ providedIn: "root" })
export class ApiService {
  private readonly http = inject(HttpClient);

  session() {
    return this.http.get<Session>("/api/session");
  }

  policies(query = "", product = "") {
    return this.http.get<PolicySummary[]>("/api/policies", {
      params: { query, product },
    });
  }

  policy(id: string) {
    return this.http.get<PolicyDetail>(`/api/policies/${id}`);
  }

  history(id: string) {
    return this.http.get<PolicyHistory[]>(`/api/policies/${id}/history`);
  }

  createEndorsement(id: string, request: CreateEndorsement) {
    return this.http.post<Endorsement>(
      `/api/policies/${id}/endorsements`,
      request,
    );
  }

  endorsements() {
    return this.http.get<Endorsement[]>("/api/endorsements");
  }

  endorsement(id: string) {
    return this.http.get<Endorsement>(`/api/endorsements/${id}`);
  }

  rate(id: string) {
    return this.http.post<Endorsement>(`/api/endorsements/${id}/rate`, {});
  }

  issue(id: string) {
    return this.http.post<Endorsement>(`/api/endorsements/${id}/issue`, {});
  }

  competingUpdate(policyId: string) {
    return this.http.post<PolicySummary>(
      `/api/policies/${policyId}/training/competing-update`,
      {},
    );
  }

  documents() {
    return this.http.get<DocumentJob[]>("/api/documents");
  }

  processDocument(id: string, simulateFailure = false) {
    return this.http.post<DocumentJob>(`/api/documents/${id}/process`, {
      simulateFailure,
    });
  }

  documentContent(id: string) {
    return this.http.get(`/api/documents/${id}/content`, {
      responseType: "text",
    });
  }

  audit() {
    return this.http.get<AuditRecord[]>("/api/audit");
  }
}

export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0 || error.status === 502 || error.status === 504) {
      return "Cannot reach the API. Check that Spring Boot is running on port 8080.";
    }
    const body = error.error as {
      message?: string;
      fieldErrors?: Record<string, string>;
    } | null;
    const fields = body?.fieldErrors
      ? Object.entries(body.fieldErrors)
          .map(([name, message]) => `${name}: ${message}`)
          .join(" · ")
      : "";
    return `${body?.message || "Request failed. Please try again."}${fields ? ` ${fields}` : ""}`;
  }
  return "Something went wrong. Please try again.";
}
