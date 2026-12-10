package com.harbor.shared;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** API data is separate from database entities. */
public final class ApiDtos {
    private ApiDtos() {
    }

    public record SessionView(String username, String role, LocalDate businessDate) {
    }

    public record PolicySummary(
            String id, String insuredName, String product, String city, String agency,
            String status, LocalDate termStart, LocalDate termEnd,
            int businessVersion, BigDecimal annualPremium) {
    }

    public record CoverageView(
            String id, String locationNumber, String buildingNumber,
            String classificationCode, String code, String coverageType, BigDecimal limit) {
    }

    public record CoverageTotal(
            String locationNumber, String code, String coverageType, BigDecimal limit) {
    }

    public record PolicyDetail(
            PolicySummary policy, List<CoverageView> coverages, List<CoverageTotal> totals) {
    }

    public record HistoryView(
            int businessVersion, BigDecimal annualPremium,
            List<CoverageView> coverages, Instant createdAt) {
    }

    public record CreateEndorsementRequest(
            @NotNull LocalDate effectiveDate,
            @NotNull @DecimalMin("10000.00") @DecimalMax("2000000.00")
            @Digits(integer = 7, fraction = 2) BigDecimal newLimit,
            @Min(1) int basePolicyVersion) {
    }

    public record EndorsementView(
            String id, String policyId, String coverageId, int basePolicyVersion,
            LocalDate effectiveDate, BigDecimal oldLimit, BigDecimal newLimit,
            BigDecimal annualDelta, BigDecimal termDelta, String status, Instant createdAt) {
    }

    public record DocumentView(
            String id, String policyId, int policyVersion, String eventId,
            String status, int attempts, String errorMessage, Instant createdAt) {
    }

    public record ProcessDocumentRequest(boolean simulateFailure) {
    }

    public record AuditView(
            Long id, String policyId, String actor, String action, String detail, Instant createdAt) {
    }
}
