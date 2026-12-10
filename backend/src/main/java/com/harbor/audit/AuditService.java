package com.harbor.audit;

import com.harbor.policy.PolicyRepository;
import com.harbor.security.PolicyAccess;
import com.harbor.shared.ApiDtos.AuditView;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditRepository records;
    private final PolicyRepository policies;
    private final PolicyAccess access;

    public AuditService(AuditRepository records, PolicyRepository policies, PolicyAccess access) {
        this.records = records;
        this.policies = policies;
        this.access = access;
    }

    public void record(String policyId, String action, String detail) {
        var record = new AuditRecord();
        record.setPolicyId(policyId);
        record.setActor(access.username());
        record.setAction(action);
        record.setDetail(detail);
        record.setCreatedAt(Instant.now());
        records.save(record);
    }

    @Transactional(readOnly = true)
    public List<AuditView> list() {
        var allowed = policies.findAll().stream().filter(access::canRead).map(policy -> policy.getId()).toList();
        return records.findAllByOrderByCreatedAtDescIdDesc().stream()
                .filter(record -> allowed.contains(record.getPolicyId()))
                .map(record -> new AuditView(record.getId(), record.getPolicyId(), record.getActor(),
                        record.getAction(), record.getDetail(), record.getCreatedAt()))
                .toList();
    }
}
