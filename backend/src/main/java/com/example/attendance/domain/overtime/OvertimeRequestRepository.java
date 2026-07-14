package com.example.attendance.domain.overtime;

import com.example.attendance.domain.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OvertimeRequestRepository extends JpaRepository<OvertimeRequest, Long> {

    List<OvertimeRequest> findByApplicantId(Long applicantId);

    List<OvertimeRequest> findByApplicantDepartmentIdAndStatus(Long departmentId, RequestStatus status);
}
