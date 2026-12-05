package ru.kpk.courses_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.kpk.courses_service.dto.CourseRequest;
import ru.kpk.courses_service.model.Course;
import ru.kpk.courses_service.service.CourseService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // TODO: получать teacherId из JWT-токена вместо параметра запроса
    @PostMapping
    public ResponseEntity<Course> createCourse(
            @RequestParam UUID teacherId,
            @RequestBody CourseRequest request
    ) {
        return ResponseEntity.ok(courseService.createCourse(teacherId, request));
    }

    @GetMapping("/catalog")
    public ResponseEntity<List<Course>> getCatalog() {
        return ResponseEntity.ok(courseService.getPublishedCourses());
    }
}
