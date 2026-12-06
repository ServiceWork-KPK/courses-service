package ru.kpk.courses_service.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import ru.kpk.courses_service.model.Course;
import ru.kpk.courses_service.model.Enrollment;
import ru.kpk.courses_service.model.EnrollmentStatus;
import ru.kpk.courses_service.patterns.state.*;
import ru.kpk.courses_service.repository.CourseRepository;
import ru.kpk.courses_service.repository.EnrollmentRepository;

import java.util.List;
import java.util.UUID;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final ApplicationEventPublisher eventPublisher;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             CourseRepository courseRepository,
                             ApplicationEventPublisher eventPublisher) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.eventPublisher = eventPublisher;
    }

    public Enrollment enroll(UUID userId, UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Курс не найден"));

        if (!course.getStatus().name().equals("PUBLISHED")) {
            throw new RuntimeException("Записаться можно только на опубликованный курс");
        }

        if (enrollmentRepository.existsByUserIdAndCourseId(userId, courseId)) {
            throw new RuntimeException("Вы уже записаны на этот курс");
        }

        if (course.getCapacity() != null) {
            long activeCount = enrollmentRepository.countByCourseIdAndStatus(courseId, EnrollmentStatus.ACTIVE);
            if (activeCount >= course.getCapacity()) {
                throw new RuntimeException("Свободных мест нет");
            }
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setUserId(userId);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.PENDING_PAYMENT);

        return enrollmentRepository.save(enrollment);
    }

    public Enrollment pay(UUID enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Запись не найдена"));

        EnrollmentContext context = new EnrollmentContext(eventPublisher);
        syncContextWithStatus(context, enrollment.getStatus());

        context.pay();
        enrollment.setStatus(EnrollmentStatus.valueOf(context.getStatus()));
        return enrollmentRepository.save(enrollment);
    }

    public Enrollment approve(UUID enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Запись не найдена"));

        EnrollmentContext context = new EnrollmentContext(eventPublisher);
        syncContextWithStatus(context, enrollment.getStatus());

        context.approve();
        enrollment.setStatus(EnrollmentStatus.valueOf(context.getStatus()));
        return enrollmentRepository.save(enrollment);
    }

    public Enrollment complete(UUID enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Запись не найдена"));

        EnrollmentContext context = new EnrollmentContext(eventPublisher);
        syncContextWithStatus(context, enrollment.getStatus());

        context.complete();
        enrollment.setStatus(EnrollmentStatus.valueOf(context.getStatus()));
        return enrollmentRepository.save(enrollment);
    }

    private void syncContextWithStatus(EnrollmentContext context, EnrollmentStatus status) {
        switch (status) {
            case PENDING_PAYMENT -> context.setCurrentState(new PendingPaymentState());
            case PENDING_REVIEW -> context.setCurrentState(new PendingReviewState());
            case ACTIVE -> context.setCurrentState(new ActiveState());
            case COMPLETED -> context.setCurrentState(new CompletedState());
            case REJECTED -> context.setCurrentState(new RejectedState());
        }
    }

    public List<Enrollment> getUserEnrollments(UUID userId) {
        return enrollmentRepository.findAllByUserId(userId);
    }
}