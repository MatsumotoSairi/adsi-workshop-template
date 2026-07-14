package com.example.attendance.domain.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);

    List<Attendance> findByEmployeeIdAndWorkDateBetween(Long employeeId, LocalDate start, LocalDate end);

    List<Attendance> findByWorkDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT a FROM Attendance a JOIN FETCH a.employee e JOIN FETCH e.department " +
            "WHERE a.workDate BETWEEN :start AND :end " +
            "AND (:employeeId IS NULL OR e.id = :employeeId) " +
            "AND (:departmentId IS NULL OR e.department.id = :departmentId) " +
            "ORDER BY e.id, a.workDate")
    List<Attendance> findAllFiltered(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("employeeId") Long employeeId,
            @Param("departmentId") Long departmentId);
}
