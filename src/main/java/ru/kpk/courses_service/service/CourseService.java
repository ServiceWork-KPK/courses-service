package ru.kpk.courses_service.service;

import org.springframework.stereotype.Service;
import ru.kpk.courses_service.dto.CourseRequest;
import ru.kpk.courses_service.model.Course;
import ru.kpk.courses_service.model.CourseStatus;
import ru.kpk.courses_service.repository.CourseRepository;

import java.util.List;
import java.util.UUID;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Course createCourse(UUID teacherId, CourseRequest request) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new RuntimeException("Название курса не может быть пустым");
        }
        if (request.getPrice() == null || request.getPrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Цена не может быть отрицательной");
        }
        if (request.getDuration() == null || request.getDuration() <= 0) {
            throw new RuntimeException("Длительность должна быть положительной");
        }

        Course course = new Course();
        course.setTeacherId(teacherId);
        course.setTitle(request.getTitle());
        course.setPrice(request.getPrice());
        course.setDuration(request.getDuration());
        course.setCapacity(request.getCapacity());
        course.setStatus(request.getStatus() != null
                ? CourseStatus.valueOf(request.getStatus())
                : CourseStatus.DRAFT);

        return courseRepository.save(course);
    }

    public List<Course> getPublishedCourses() {
        return courseRepository.findAll().stream()
                .filter(c -> c.getStatus() == CourseStatus.PUBLISHED)
                .toList();
    }
}
