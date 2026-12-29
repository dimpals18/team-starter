package com.teamstarter.backend.repository;

import com.teamstarter.backend.entity.Application;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ApplicationApprovalRepository
        extends JpaRepository<Application, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a FROM ApprovalApplication a
        WHERE a.id = :applicationId
        AND a.institution.id = :institutionId
    """)
    Optional<Application> findByIdAndInstitutionWithLock(
            @Param("applicationId") Long applicationId,
            @Param("institutionId") Long institutionId
    );
}