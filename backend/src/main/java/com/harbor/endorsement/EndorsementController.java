package com.harbor.endorsement;

import com.harbor.shared.ApiDtos.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class EndorsementController {
    private final EndorsementService endorsements;

    public EndorsementController(EndorsementService endorsements) {
        this.endorsements = endorsements;
    }

    @GetMapping("/endorsements")
    public List<EndorsementView> list() {
        return endorsements.list();
    }

    @GetMapping("/endorsements/{id}")
    public EndorsementView get(@PathVariable String id) {
        return endorsements.get(id);
    }

    @PostMapping("/policies/{id}/endorsements")
    public ResponseEntity<EndorsementView> create(@PathVariable String id,
                                                 @Valid @RequestBody CreateEndorsementRequest request) {
        EndorsementView created = endorsements.create(id, request);
        return ResponseEntity.created(URI.create("/api/endorsements/" + created.id())).body(created);
    }

    @PostMapping("/endorsements/{id}/rate")
    public EndorsementView rate(@PathVariable String id) {
        return endorsements.rate(id);
    }

    @PostMapping("/endorsements/{id}/issue")
    public EndorsementView issue(@PathVariable String id) {
        return endorsements.issue(id);
    }
}
