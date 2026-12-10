package com.harbor.policy;

import com.harbor.shared.ApiDtos.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {
    private final PolicyService policies;

    public PolicyController(PolicyService policies) {
        this.policies = policies;
    }

    @GetMapping
    public List<PolicySummary> search(@RequestParam(defaultValue = "") String query,
                                      @RequestParam(defaultValue = "") String product) {
        return policies.search(query, product);
    }

    @GetMapping("/{id}")
    public PolicyDetail detail(@PathVariable String id) {
        return policies.detail(id);
    }

    @GetMapping("/{id}/history")
    public List<HistoryView> history(@PathVariable String id) {
        return policies.history(id);
    }

    @PostMapping("/{id}/training/competing-update")
    public PolicySummary competingUpdate(@PathVariable String id) {
        return policies.simulateCompetingUpdate(id);
    }
}
