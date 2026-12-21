
package com.teamstarter.backend.repository;

import com.teamstarter.backend.model.ApplicationDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApplicationDocumentRepository extends JpaRepository<ApplicationDocument, Long> {
    boolean existsByMobileOrCetRollNumber(String mobile, String cetRollNumber);
}

