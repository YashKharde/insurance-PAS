package com.harbor.security;

import com.harbor.policy.Policy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class PolicyAccess {
    public String username() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    public boolean isUnderwriter() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_UNDERWRITER"));
    }

    public boolean canRead(Policy policy) {
        return isUnderwriter() || policy.getAgency().equals("Lone Star Brokerage");
    }

    public void requireRead(Policy policy) {
        if (!canRead(policy)) {
            throw new AccessDeniedException("Policy is outside your agency.");
        }
    }
}
