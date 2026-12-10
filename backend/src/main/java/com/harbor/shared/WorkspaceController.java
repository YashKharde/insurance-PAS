package com.harbor.shared;

import com.harbor.audit.AuditService;
import com.harbor.security.PolicyAccess;
import com.harbor.shared.ApiDtos.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WorkspaceController {
    private final PolicyAccess access;
    private final AuditService audit;
    private final LocalDate businessDate;

    public WorkspaceController(PolicyAccess access, AuditService audit,
                               @Value("${lab.business-date}") LocalDate businessDate) {
        this.access = access;
        this.audit = audit;
        this.businessDate = businessDate;
    }

    @GetMapping("/api/session")
    public SessionView session() {
        return new SessionView(access.username(), access.isUnderwriter() ? "Underwriter" : "Agent", businessDate);
    }

    @GetMapping("/api/audit")
    public List<AuditView> audit() {
        return audit.list();
    }
}
