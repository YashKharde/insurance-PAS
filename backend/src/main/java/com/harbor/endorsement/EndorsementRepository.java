package com.harbor.endorsement;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EndorsementRepository extends JpaRepository<Endorsement, String> {
    List<Endorsement> findAllByOrderByCreatedAtDesc();
    boolean existsByOpenPolicyId(String policyId);
}
