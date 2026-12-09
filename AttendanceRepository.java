package com.smarthr.repository;
import com.smarthr.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);
    List<Attendance> findAllByOrderByWorkDateDesc();
    long countByWorkDateAndStatus(LocalDate date, String status);
}
