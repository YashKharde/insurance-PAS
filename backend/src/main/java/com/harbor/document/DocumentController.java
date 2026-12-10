package com.harbor.document;

import com.harbor.shared.ApiDtos.*;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documents;

    public DocumentController(DocumentService documents) {
        this.documents = documents;
    }

    @GetMapping
    public List<DocumentView> list() {
        return documents.list();
    }

    @PostMapping("/{id}/process")
    public DocumentView process(@PathVariable String id, @RequestBody ProcessDocumentRequest request) {
        return documents.process(id, request.simulateFailure());
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<String> download(@PathVariable String id) {
        return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN)
                .body(documents.content(id));
    }
}
