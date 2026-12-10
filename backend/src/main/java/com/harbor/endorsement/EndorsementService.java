package com.harbor.endorsement;

import com.harbor.audit.AuditService;
import com.harbor.document.DocumentService;
import com.harbor.policy.*;
import com.harbor.security.PolicyAccess;
import com.harbor.shared.ApiDtos.*;
import com.harbor.shared.BusinessException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EndorsementService {
    private final EndorsementRepository endorsements;
    private final PolicyService policyService;
    private final PolicyRepository policies;
    private final CoverageRepository coverages;
    private final RatingService rating;
    private final DocumentService documents;
    private final AuditService audit;
    private final PolicyAccess access;
    private final LocalDate businessDate;

    public EndorsementService(EndorsementRepository endorsements, PolicyService policyService,
                              PolicyRepository policies, CoverageRepository coverages,
                              RatingService rating, DocumentService documents,
                              AuditService audit, PolicyAccess access,
                              @Value("${lab.business-date}") LocalDate businessDate) {
        this.endorsements = endorsements;
        this.policyService = policyService;
        this.policies = policies;
        this.coverages = coverages;
        this.rating = rating;
        this.documents = documents;
        this.audit = audit;
        this.access = access;
        this.businessDate = businessDate;
    }

    @Transactional(readOnly = true)
    public List<EndorsementView> list() {
        var allowed = policies.findAll().stream().filter(access::canRead).map(Policy::getId).toList();
        return endorsements.findAllByOrderByCreatedAtDesc().stream()
                .filter(row -> allowed.contains(row.getPolicyId())).map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public EndorsementView get(String id) {
        Endorsement endorsement = requireEndorsement(id);
        policyService.requirePolicy(endorsement.getPolicyId());
        return view(endorsement);
    }

    @Transactional
    public EndorsementView create(String policyId, CreateEndorsementRequest request) {
        Policy policy = policyService.requirePolicy(policyId);
        validateChange(policy, request.effectiveDate(), request.newLimit());
        requireVersion(policy, request.basePolicyVersion());
        if (endorsements.existsByOpenPolicyId(policyId)) {
            throw BusinessException.conflict("Continue the existing open endorsement for this policy.");
        }
        Coverage coverage = coverages.findByPolicyIdOrderByLocationNumberAscBuildingNumberAscIdAsc(policyId)
                .stream().filter(row -> row.getCode().equals("BPP"))
                .findFirst().orElseThrow(() -> BusinessException.invalid("No BPP coverage is available."));
        if (coverage.getCoverageLimit().compareTo(request.newLimit()) == 0) {
            throw BusinessException.invalid("Enter a limit different from the issued limit.");
        }
        var endorsement = new Endorsement();
        endorsement.setId("END-" + UUID.randomUUID());
        endorsement.setPolicyId(policyId);
        endorsement.setOpenPolicyId(policyId);
        endorsement.setCoverageId(coverage.getId());
        endorsement.setBasePolicyVersion(policy.getBusinessVersion());
        endorsement.setEffectiveDate(request.effectiveDate());
        endorsement.setOldLimit(coverage.getCoverageLimit());
        endorsement.setNewLimit(request.newLimit());
        endorsement.setAnnualDelta(BigDecimal.ZERO);
        endorsement.setTermDelta(BigDecimal.ZERO);
        endorsement.setStatus("Draft");
        endorsement.setCreatedAt(Instant.now());
        endorsements.saveAndFlush(endorsement);
        audit.record(policyId, "Endorsement created", endorsement.getId());
        return view(endorsement);
    }

    @Transactional
    public EndorsementView rate(String id) {
        Endorsement endorsement = requireEndorsement(id);
        Policy policy = policyService.requirePolicy(endorsement.getPolicyId());
        requireStatus(endorsement, "Draft");
        requireVersion(policy, endorsement.getBasePolicyVersion());
        validateChange(policy, endorsement.getEffectiveDate(), endorsement.getNewLimit());
        var result = rating.calculate(endorsement.getOldLimit(), endorsement.getNewLimit(),
                endorsement.getEffectiveDate(), policy.getTermStart(), policy.getTermEnd());
        endorsement.setAnnualDelta(result.annualDelta());
        endorsement.setTermDelta(result.termDelta());
        endorsement.setStatus("Rated");
        audit.record(policy.getId(), "Endorsement rated", endorsement.getId());
        return view(endorsement);
    }

    @Transactional
    @PreAuthorize("hasRole('UNDERWRITER')")
    public EndorsementView issue(String id) {
        Endorsement endorsement = requireEndorsement(id);
        Policy policy = policyService.requirePolicy(endorsement.getPolicyId());
        requireStatus(endorsement, "Rated");
        requireVersion(policy, endorsement.getBasePolicyVersion());
        validateChange(policy, endorsement.getEffectiveDate(), endorsement.getNewLimit());

        policyService.saveSnapshot(policy);
        Coverage coverage = coverages.findById(endorsement.getCoverageId()).orElseThrow();
        coverage.setCoverageLimit(endorsement.getNewLimit());
        policy.setAnnualPremium(policy.getAnnualPremium().add(endorsement.getAnnualDelta()));
        policy.setBusinessVersion(policy.getBusinessVersion() + 1);
        endorsement.setStatus("Issued");
        endorsement.setOpenPolicyId(null);

        // Flush checks optimistic locks now. All writes still roll back if any later step fails.
        policies.saveAndFlush(policy);
        documents.queue(policy, endorsement.getId(), policyService.snapshotJson(policy.getId()));
        audit.record(policy.getId(), "Endorsement issued", endorsement.getId());
        return view(endorsement);
    }

    private Endorsement requireEndorsement(String id) {
        return endorsements.findById(id).orElseThrow(() -> BusinessException.missing("Endorsement"));
    }

    private void validateChange(Policy policy, LocalDate date, BigDecimal limit) {
        if (!policy.getStatus().equals("Active")) {
            throw BusinessException.invalid("Only active policies can be endorsed.");
        }
        if (date == null || date.isBefore(businessDate) || date.isBefore(policy.getTermStart())
                || !date.isBefore(policy.getTermEnd())) {
            throw BusinessException.invalid("Effective date must be on or after " + businessDate
                    + " and before " + policy.getTermEnd() + ".");
        }
        if (limit == null || limit.compareTo(new BigDecimal("10000")) < 0
                || limit.compareTo(new BigDecimal("2000000")) > 0 || limit.scale() > 2) {
            throw BusinessException.invalid("BPP limit must be $10,000–$2,000,000, with at most two decimals.");
        }
    }

    private void requireVersion(Policy policy, int expected) {
        if (policy.getBusinessVersion() != expected) {
            throw BusinessException.conflict("Policy changed from v" + expected + " to v"
                    + policy.getBusinessVersion() + ". Review the latest policy before continuing.");
        }
    }

    private void requireStatus(Endorsement endorsement, String expected) {
        if (!endorsement.getStatus().equals(expected)) {
            throw BusinessException.conflict("This action requires a " + expected + " endorsement.");
        }
    }

    private EndorsementView view(Endorsement row) {
        return new EndorsementView(row.getId(), row.getPolicyId(), row.getCoverageId(),
                row.getBasePolicyVersion(), row.getEffectiveDate(), row.getOldLimit(), row.getNewLimit(),
                row.getAnnualDelta(), row.getTermDelta(), row.getStatus(), row.getCreatedAt());
    }
}
