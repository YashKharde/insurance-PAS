export interface Session {
  username: string;
  role: "Underwriter" | "Agent";
  businessDate: string;
}

export interface PolicySummary {
  id: string;
  insuredName: string;
  product: string;
  city: string;
  agency: string;
  status: string;
  termStart: string;
  termEnd: string;
  businessVersion: number;
  annualPremium: number;
}

export interface Coverage {
  id: string;
  locationNumber: string;
  buildingNumber: string;
  classificationCode: string;
  code: string;
  coverageType: string;
  limit: number;
}

export interface CoverageTotal {
  locationNumber: string;
  code: string;
  coverageType: string;
  limit: number;
}

export interface PolicyDetail {
  policy: PolicySummary;
  coverages: Coverage[];
  totals: CoverageTotal[];
}

export interface PolicyHistory {
  businessVersion: number;
  annualPremium: number;
  coverages: Coverage[];
  createdAt: string;
}

export interface CreateEndorsement {
  effectiveDate: string;
  newLimit: number;
  basePolicyVersion: number;
}

export interface Endorsement {
  id: string;
  policyId: string;
  coverageId: string;
  basePolicyVersion: number;
  effectiveDate: string;
  oldLimit: number;
  newLimit: number;
  annualDelta: number;
  termDelta: number;
  status: "Draft" | "Rated" | "Issued";
  createdAt: string;
}

export interface DocumentJob {
  id: string;
  policyId: string;
  policyVersion: number;
  eventId: string;
  status: string;
  attempts: number;
  errorMessage: string | null;
  createdAt: string;
}

export interface AuditRecord {
  id: number;
  policyId: string;
  actor: string;
  action: string;
  detail: string;
  createdAt: string;
}
