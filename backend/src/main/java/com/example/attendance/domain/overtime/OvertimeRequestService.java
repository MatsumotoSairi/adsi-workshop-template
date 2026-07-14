package com.example.attendance.domain.overtime;

import com.example.attendance.domain.overtime.dto.OvertimeRequestCreateRequest;

import java.util.List;

public interface OvertimeRequestService {

    OvertimeRequest create(Long applicantId, OvertimeRequestCreateRequest request);

    List<OvertimeRequest> getMyRequests(Long applicantId);

    void cancel(Long requestId, Long applicantId);

    List<OvertimeRequest> getPending(Long managerId);

    OvertimeRequest approve(Long requestId, Long managerId);

    OvertimeRequest reject(Long requestId, Long managerId, String comment);
}
