package com.smarthr.controller;

import com.smarthr.entity.Employee;
import com.smarthr.entity.LeaveRequest;
import com.smarthr.repository.EmployeeRepository;
import com.smarthr.repository.LeaveRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {
    private final LeaveRequestRepository leaveRepo;
    private final EmployeeRepository employeeRepo;
    public LeaveController(LeaveRequestRepository l, EmployeeRepository e) {
        this.leaveRepo = l; this.employeeRepo = e;
    }

    @GetMapping public List<LeaveRequest> all() { return leaveRepo.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequest apply(@RequestBody LeaveRequest request) {
        if (request.getEmployee() == null || request.getEmployee().getId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee ID is required");
        Employee employee = employeeRepo.findById(request.getEmployee().getId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
        if (request.getStartDate() == null || request.getEndDate() == null ||
                request.getEndDate().isBefore(request.getStartDate()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid leave dates");
        if (request.getReason() == null || request.getReason().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reason is required");
        request.setId(null);
        request.setEmployee(employee);
        request.setStatus("PENDING");
        return leaveRepo.save(request);
    }

    @PutMapping("/{id}/decision")
    public LeaveRequest decide(@PathVariable Long id, @RequestParam String status) {
        if (!List.of("APPROVED", "REJECTED").contains(status.toUpperCase()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be APPROVED or REJECTED");
        LeaveRequest request = leaveRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave request not found"));
        request.setStatus(status.toUpperCase());
        return leaveRepo.save(request);
    }
}
