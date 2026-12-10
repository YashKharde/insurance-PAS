package com.harbor.policy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoverageRepository extends JpaRepository<Coverage, String> {
    List<Coverage> findByPolicyIdOrderByLocationNumberAscBuildingNumberAscIdAsc(String policyId);
}
