package com.teamstarter.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.teamstarter.backend.model.Application;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    boolean existsByMobileOrCetRollNumber(
            String mobile,
            String cetRollNumber
    );
}