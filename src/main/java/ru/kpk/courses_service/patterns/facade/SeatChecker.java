package ru.kpk.courses_service.patterns.facade;

import org.springframework.stereotype.Component;
import ru.kpk.courses_service.model.Course;
import ru.kpk.courses_service.model.EnrollmentStatus;
import ru.kpk.courses_service.repository.CourseRepository;
import ru.kpk.courses_service.repository.EnrollmentRepository;

import java.util.UUID;

@Component
public class SeatChecker {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    public SeatChecker(EnrollmentRepository enrollmentRepository, CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
    }

    public boolean hasAvailableSeats(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Курс не найден"));
        System.out.println("Проверка мест для курса: " + course.getTitle());

        if (course.getCapacity() == null) {
            return true;
        }

        long activeCount = enrollmentRepository.countByCourseIdAndStatus(courseId, EnrollmentStatus.ACTIVE);
        return activeCount < course.getCapacity();
    }
}
