import { Routes } from "@angular/router";
import { PolicyListComponent } from "./policies/policy-list.component";
import { PolicyDetailComponent } from "./policies/policy-detail.component";
import { EndorsementListComponent } from "./endorsements/endorsement-list.component";
import { EndorsementDetailComponent } from "./endorsements/endorsement-detail.component";
import { DocumentsComponent } from "./documents/documents.component";
import { AuditComponent } from "./audit/audit.component";
import { GuideComponent } from "./learning/guide.component";
import { BacklogComponent } from "./learning/backlog.component";

export const routes: Routes = [
  { path: "policies", component: PolicyListComponent },
  { path: "policies/:id", component: PolicyDetailComponent },
  { path: "endorsements", component: EndorsementListComponent },
  { path: "endorsements/:id", component: EndorsementDetailComponent },
  { path: "documents", component: DocumentsComponent },
  { path: "audit", component: AuditComponent },
  { path: "guide", component: GuideComponent },
  { path: "backlog", component: BacklogComponent },
  { path: "**", redirectTo: "policies" },
];
