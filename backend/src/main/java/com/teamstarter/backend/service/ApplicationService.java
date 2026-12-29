package com.teamstarter.backend.service;

import com.teamstarter.backend.entity.Application;
import com.teamstarter.backend.entity.Staff;
import com.teamstarter.backend.repository.ApplicationApprovalRepository;
import com.teamstarter.backend.repository.StaffRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ApplicationService {

    private final ApplicationApprovalRepository applicationRepository;
    private final StaffRepository staffRepository;

    public ApplicationService(
            ApplicationApprovalRepository applicationRepository,
            StaffRepository staffRepository) {
        this.applicationRepository = applicationRepository;
        this.staffRepository = staffRepository;
    }

    @Transactional
    public void approveApplication(Long applicationId, String staffEmail) {

        Staff staff = staffRepository.findByEmail(staffEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Staff not found"));

        Long institutionId = staff.getInstitution().getId();

        Application application = applicationRepository
                .findByIdAndInstitutionWithLock(applicationId, institutionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Application not found"));

        if (!"PENDING".equals(application.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Application has already been processed");
        }

        application.setStatus("APPROVED");
    }
}