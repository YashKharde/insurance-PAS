package com.harbor.policy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyHistoryRepository extends JpaRepository<PolicyHistory, Long> {
    List<PolicyHistory> findByPolicyIdOrderByBusinessVersionDesc(String policyId);
}
