package com.placementtracker.backend.controller;

import com.placementtracker.backend.dto.StudentResponse;
import com.placementtracker.backend.dto.StudentUpdateRequest;
import com.placementtracker.backend.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // TODO: secure with ADMIN role check
    @GetMapping
    public List<StudentResponse> findAll() {
        return studentService.findAll();
    }

    // TODO: secure with ADMIN role check
    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentUpdateRequest request) {
        return studentService.update(id, request);
    }

    // TODO: secure with ADMIN role check; use blocked=false to unblock
    @PutMapping("/{id}/block")
    public StudentResponse setBlocked(@PathVariable Long id,
            @RequestParam(defaultValue = "true") boolean blocked) {
        return studentService.setBlocked(id, blocked);
    }
}
