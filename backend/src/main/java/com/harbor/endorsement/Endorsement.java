package com.harbor.endorsement;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;

@Entity
@Table(name = "endorsements")
public class Endorsement {
    @Id
    private String id;

    private String policyId;

    private String coverageId;

    private int basePolicyVersion;

    private LocalDate effectiveDate;

    private BigDecimal oldLimit;

    private BigDecimal newLimit;

    private BigDecimal annualDelta;

    private BigDecimal termDelta;

    private String status;

    private String openPolicyId;

    private Instant createdAt;

    @Version
    private Long rowVersion;

    public Endorsement() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPolicyId() {
        return policyId;
    }

    public void setPolicyId(String policyId) {
        this.policyId = policyId;
    }

    public String getCoverageId() {
        return coverageId;
    }

    public void setCoverageId(String coverageId) {
        this.coverageId = coverageId;
    }

    public int getBasePolicyVersion() {
        return basePolicyVersion;
    }

    public void setBasePolicyVersion(int basePolicyVersion) {
        this.basePolicyVersion = basePolicyVersion;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public BigDecimal getOldLimit() {
        return oldLimit;
    }

    public void setOldLimit(BigDecimal oldLimit) {
        this.oldLimit = oldLimit;
    }

    public BigDecimal getNewLimit() {
        return newLimit;
    }

    public void setNewLimit(BigDecimal newLimit) {
        this.newLimit = newLimit;
    }

    public BigDecimal getAnnualDelta() {
        return annualDelta;
    }

    public void setAnnualDelta(BigDecimal annualDelta) {
        this.annualDelta = annualDelta;
    }

    public BigDecimal getTermDelta() {
        return termDelta;
    }

    public void setTermDelta(BigDecimal termDelta) {
        this.termDelta = termDelta;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOpenPolicyId() {
        return openPolicyId;
    }

    public void setOpenPolicyId(String openPolicyId) {
        this.openPolicyId = openPolicyId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Long getRowVersion() {
        return rowVersion;
    }

}
