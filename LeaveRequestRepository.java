package com.smarthr.repository;
import com.smarthr.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    long countByStatus(String status);
}
