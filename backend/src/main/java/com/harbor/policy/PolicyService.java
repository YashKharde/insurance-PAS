package com.harbor.policy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harbor.audit.AuditService;
import com.harbor.security.PolicyAccess;
import com.harbor.shared.ApiDtos.*;
import com.harbor.shared.BusinessException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PolicyService {
    private final PolicyRepository policies;
    private final CoverageRepository coverages;
    private final PolicyHistoryRepository history;
    private final PolicyAccess access;
    private final ObjectMapper mapper;
    private final AuditService audit;

    public PolicyService(PolicyRepository policies, CoverageRepository coverages,
                         PolicyHistoryRepository history, PolicyAccess access,
                         ObjectMapper mapper, AuditService audit) {
        this.policies = policies;
        this.coverages = coverages;
        this.history = history;
        this.access = access;
        this.mapper = mapper;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<PolicySummary> search(String query, String product) {
        String searchText = query.trim().toLowerCase(Locale.ROOT);
        // Small training book. CL-277 replaces this with a paged database query.
        return policies.findAll().stream()
                .filter(access::canRead)
                .filter(policy -> product.isBlank() || policy.getProduct().equals(product))
                .filter(policy -> (policy.getId() + " " + policy.getInsuredName())
                        .toLowerCase(Locale.ROOT).contains(searchText))
                .sorted(Comparator.comparing(Policy::getId))
                .map(this::summary)
                .toList();
    }

    @Transactional(readOnly = true)
    public PolicyDetail detail(String id) {
        Policy policy = requirePolicy(id);
        List<CoverageView> rows = coverageViews(id);
        return new PolicyDetail(summary(policy), rows, aggregate(rows));
    }

    public Policy requirePolicy(String id) {
        Policy policy = policies.findById(id).orElseThrow(() -> BusinessException.missing("Policy"));
        access.requireRead(policy);
        return policy;
    }

    public List<CoverageView> coverageViews(String policyId) {
        return coverages.findByPolicyIdOrderByLocationNumberAscBuildingNumberAscIdAsc(policyId).stream()
                .map(row -> new CoverageView(row.getId(), row.getLocationNumber(), row.getBuildingNumber(),
                        row.getClassificationCode(), row.getCode(), row.getCoverageType(), row.getCoverageLimit()))
                .toList();
    }

    public List<CoverageTotal> aggregate(List<CoverageView> rows) {
        record Key(String location, String code, String type) {
        }
        Map<Key, BigDecimal> totals = new LinkedHashMap<>();
        for (CoverageView row : rows) {
            Key key = new Key(row.locationNumber(), row.code(), row.coverageType());
            totals.merge(key, row.limit(), BigDecimal::add);
        }
        return totals.entrySet().stream()
                .map(entry -> new CoverageTotal(entry.getKey().location(), entry.getKey().code(),
                        entry.getKey().type(), entry.getValue()))
                .toList();
    }

    public void saveSnapshot(Policy policy) {
        var snapshot = new PolicyHistory();
        snapshot.setPolicyId(policy.getId());
        snapshot.setBusinessVersion(policy.getBusinessVersion());
        snapshot.setAnnualPremium(policy.getAnnualPremium());
        snapshot.setCoverageSnapshot(snapshotJson(policy.getId()));
        snapshot.setCreatedAt(Instant.now());
        history.save(snapshot);
    }

    public String snapshotJson(String policyId) {
        try {
            return mapper.writeValueAsString(coverageViews(policyId));
        } catch (JsonProcessingException error) {
            throw new IllegalStateException("Could not save coverage snapshot", error);
        }
    }

    @Transactional(readOnly = true)
    public List<HistoryView> history(String id) {
        requirePolicy(id);
        return history.findByPolicyIdOrderByBusinessVersionDesc(id).stream()
                .map(row -> new HistoryView(row.getBusinessVersion(), row.getAnnualPremium(),
                        readSnapshot(row.getCoverageSnapshot()), row.getCreatedAt()))
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('UNDERWRITER')")
    public PolicySummary simulateCompetingUpdate(String id) {
        Policy policy = requirePolicy(id);
        saveSnapshot(policy);
        policy.setBusinessVersion(policy.getBusinessVersion() + 1);
        policies.saveAndFlush(policy);
        audit.record(id, "Competing update simulated", "Version advanced for the conflict exercise.");
        return summary(policy);
    }

    private List<CoverageView> readSnapshot(String json) {
        try {
            return mapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException error) {
            throw new IllegalStateException("Could not read coverage snapshot", error);
        }
    }

    private PolicySummary summary(Policy policy) {
        return new PolicySummary(policy.getId(), policy.getInsuredName(), policy.getProduct(),
                policy.getCity(), policy.getAgency(), policy.getStatus(), policy.getTermStart(),
                policy.getTermEnd(), policy.getBusinessVersion(), policy.getAnnualPremium());
    }
}
