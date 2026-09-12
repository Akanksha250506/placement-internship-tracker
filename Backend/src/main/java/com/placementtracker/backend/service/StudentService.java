package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.StudentResponse;
import com.placementtracker.backend.dto.StudentUpdateRequest;
import com.placementtracker.backend.entity.Student;
import com.placementtracker.backend.exception.ResourceNotFoundException;
import com.placementtracker.backend.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public StudentResponse update(Long id, StudentUpdateRequest request) {
        Student student = getEntity(id);
        student.setCgpa(request.cgpa());
        student.setBranch(request.branch());
        student.setResumeUrl(request.resumeUrl());
        student.setSkills(request.skills());
        student.setPassingYear(request.passingYear());
        student.setBacklogs(request.backlogs());
        return toResponse(student);
    }

    public StudentResponse setBlocked(Long id, boolean blocked) {
        Student student = getEntity(id);
        student.setBlocked(blocked);
        return toResponse(student);
    }

    private Student getEntity(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }

    private StudentResponse toResponse(Student student) {
        var user = student.getUser();
        return new StudentResponse(student.getId(), user.getId(), user.getName(), user.getEmail(), student.getCgpa(),
                student.getBranch(), student.getResumeUrl(), student.getSkills(), student.getPhone(), student.isBlocked(),
                student.getPassingYear(), student.getBacklogs());
    }
}
