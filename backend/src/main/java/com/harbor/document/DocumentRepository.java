package com.harbor.document;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<DocumentJob, String> {
    List<DocumentJob> findAllByOrderByCreatedAtDesc();
}
