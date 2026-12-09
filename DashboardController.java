package com.smarthr.controller;

import com.smarthr.repository.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final EmployeeRepository employees;
    private final AttendanceRepository attendance;
    private final LeaveRequestRepository leaves;
    public DashboardController(EmployeeRepository e, AttendanceRepository a, LeaveRequestRepository l) {
        employees=e; attendance=a; leaves=l;
    }

    @GetMapping
    public Map<String, Long> summary() {
        LocalDate today = LocalDate.now();
        return Map.of(
            "totalEmployees", employees.count(),
            "presentToday", attendance.countByWorkDateAndStatus(today, "PRESENT"),
            "pendingLeaves", leaves.countByStatus("PENDING"),
            "approvedLeaves", leaves.countByStatus("APPROVED")
        );
    }
}
