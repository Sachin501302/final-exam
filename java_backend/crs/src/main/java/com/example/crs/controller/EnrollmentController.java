package com.example.crs.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.crs.model.Course;
import com.example.crs.model.CourseRepository;
import com.example.crs.model.Enrollment;
import com.example.crs.model.EnrollmentRequest;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class EnrollmentController {

    // In-memory store. Survives logout, lost when the backend restarts.
    private static final List<Enrollment> enrollments = new CopyOnWriteArrayList<>();

    @Autowired
    CourseRepository courseRepository;

    @PostMapping("/enrollments")
    public ResponseEntity<?> enrollCourse(@RequestBody EnrollmentRequest request) {
        if (request == null
                || request.getStudentId() == null
                || request.getStudentId().trim().isEmpty()
                || request.getCourseId() == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "studentId and courseId are required.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        Optional<Course> course = courseRepository.findById(request.getCourseId());
        if (course.isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Course not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        String studentId = request.getStudentId().trim();
        boolean alreadyEnrolled = enrollments.stream()
                .anyMatch(item -> studentId.equals(item.getStudentId())
                        && request.getCourseId().equals(item.getCourseId()));
        if (alreadyEnrolled) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "You are already enrolled in this course.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        Enrollment enrollment = new Enrollment(studentId, course.get());
        enrollments.add(enrollment);
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollment);
    }

    @GetMapping("/enrollments")
    public ResponseEntity<?> getEnrolledCourses(@RequestParam String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "studentId is required.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        String id = studentId.trim();
        List<Enrollment> matching = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            if (id.equals(enrollment.getStudentId())) {
                matching.add(enrollment);
            }
        }
        return ResponseEntity.ok(matching);
    }
}
