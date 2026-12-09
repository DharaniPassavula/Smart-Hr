package com.smarthr.controller;

import com.smarthr.entity.Attendance;
import com.smarthr.entity.Employee;
import com.smarthr.repository.AttendanceRepository;
import com.smarthr.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceRepository attendanceRepo;
    private final EmployeeRepository employeeRepo;
    public AttendanceController(AttendanceRepository a, EmployeeRepository e) {
        this.attendanceRepo = a; this.employeeRepo = e;
    }

    @GetMapping public List<Attendance> all() { return attendanceRepo.findAllByOrderByWorkDateDesc(); }

    @PostMapping("/check-in/{employeeId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Attendance checkIn(@PathVariable Long employeeId) {
        Employee employee = employeeRepo.findById(employeeId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
        LocalDate today = LocalDate.now();
        if (attendanceRepo.findByEmployeeIdAndWorkDate(employeeId, today).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Attendance already started today");
        Attendance record = new Attendance();
        record.setEmployee(employee);
        record.setWorkDate(today);
        record.setCheckIn(LocalTime.now());
        record.setStatus("PRESENT");
        return attendanceRepo.save(record);
    }

    @PutMapping("/check-out/{attendanceId}")
    public Attendance checkOut(@PathVariable Long attendanceId) {
        Attendance record = attendanceRepo.findById(attendanceId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Attendance record not found"));
        if (record.getCheckOut() != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already checked out");
        record.setCheckOut(LocalTime.now());
        return attendanceRepo.save(record);
    }
}
