package com.harbor.document;

import com.harbor.audit.AuditService;
import com.harbor.policy.Policy;
import com.harbor.policy.PolicyRepository;
import com.harbor.security.PolicyAccess;
import com.harbor.shared.ApiDtos.DocumentView;
import com.harbor.shared.BusinessException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentService {
    private final DocumentRepository documents;
    private final PolicyRepository policies;
    private final PolicyAccess access;
    private final AuditService audit;

    public DocumentService(DocumentRepository documents, PolicyRepository policies,
                           PolicyAccess access, AuditService audit) {
        this.documents = documents;
        this.policies = policies;
        this.access = access;
        this.audit = audit;
    }

    public void queue(Policy policy, String endorsementId, String snapshot) {
        var job = new DocumentJob();
        job.setId("DOC-" + UUID.randomUUID());
        job.setPolicyId(policy.getId());
        job.setPolicyVersion(policy.getBusinessVersion());
        job.setEventId("evt-" + endorsementId);
        job.setStatus("Queued");
        job.setAttempts(0);
        job.setCreatedAt(Instant.now());
        job.setContent("HARBOR TRAINING SUMMARY - NOT A CONTRACT\n"
                + policy.getId() + " / version " + policy.getBusinessVersion() + "\n" + snapshot);
        documents.save(job);
    }

    @Transactional(readOnly = true)
    public List<DocumentView> list() {
        var allowed = policies.findAll().stream().filter(access::canRead).map(Policy::getId).toList();
        return documents.findAllByOrderByCreatedAtDesc().stream()
                .filter(row -> allowed.contains(row.getPolicyId())).map(this::view).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('UNDERWRITER')")
    public DocumentView process(String id, boolean simulateFailure) {
        DocumentJob job = requireJob(id);
        if (job.getStatus().equals("Ready")) {
            audit.record(job.getPolicyId(), "Duplicate processing ignored", job.getEventId());
            return view(job);
        }
        job.setAttempts(job.getAttempts() + 1);
        job.setStatus(simulateFailure ? "Failed" : "Ready");
        job.setErrorMessage(simulateFailure ? "Template service timeout (training example)" : null);
        audit.record(job.getPolicyId(), simulateFailure ? "Document failed" : "Document ready", id);
        return view(job);
    }

    @Transactional(readOnly = true)
    public String content(String id) {
        DocumentJob job = requireJob(id);
        if (!job.getStatus().equals("Ready")) {
            throw BusinessException.conflict("Process the document before downloading it.");
        }
        return job.getContent();
    }

    private DocumentJob requireJob(String id) {
        DocumentJob job = documents.findById(id).orElseThrow(() -> BusinessException.missing("Document"));
        Policy policy = policies.findById(job.getPolicyId()).orElseThrow();
        access.requireRead(policy);
        return job;
    }

    private DocumentView view(DocumentJob row) {
        return new DocumentView(row.getId(), row.getPolicyId(), row.getPolicyVersion(), row.getEventId(),
                row.getStatus(), row.getAttempts(), row.getErrorMessage(), row.getCreatedAt());
    }
}
