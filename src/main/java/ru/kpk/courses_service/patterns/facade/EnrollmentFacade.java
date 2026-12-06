package ru.kpk.courses_service.patterns.facade;

import org.springframework.stereotype.Component;
import ru.kpk.courses_service.client.AuthServiceClient;
import ru.kpk.courses_service.model.Course;
import ru.kpk.courses_service.model.Enrollment;
import ru.kpk.courses_service.model.EnrollmentStatus;
import ru.kpk.courses_service.repository.CourseRepository;
import ru.kpk.courses_service.repository.EnrollmentRepository;
import ru.kpk.courses_service.service.EnrollmentService;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class EnrollmentFacade {
    private final SeatChecker seatChecker;
    private final EnrollmentService enrollmentService;
    private final PaymentSystem paymentSystem;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AuthServiceClient authServiceClient;

    public EnrollmentFacade(SeatChecker seatChecker,
                            EnrollmentService enrollmentService,
                            PaymentSystem paymentSystem,
                            CourseRepository courseRepository,
                            EnrollmentRepository enrollmentRepository,
                            AuthServiceClient authServiceClient) {
        this.seatChecker = seatChecker;
        this.enrollmentService = enrollmentService;
        this.paymentSystem = paymentSystem;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.authServiceClient = authServiceClient;
    }

    public Enrollment enroll(UUID userId, UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Курс не найден"));
        String studentName = authServiceClient.getUserName(userId);

        System.out.println("Запись на курс '" + course.getTitle() + "'.");

        // Проверка свободных мест
        if (!seatChecker.hasAvailableSeats(courseId)) {
            throw new RuntimeException("Ошибка: свободных мест нет.");
        }

        // Создание записи
        Enrollment enrollment = enrollmentService.enroll(userId, courseId);

        // Оплата, если курс платный
        boolean isPaid = course.getPrice() != null && course.getPrice().compareTo(BigDecimal.ZERO) > 0;

        if (isPaid) {
            try {
                // Используем цену курса, а не переданную с клиента
                paymentSystem.processPayment(studentName, course.getTitle(), course.getPrice().doubleValue());
                enrollment = enrollmentService.pay(enrollment.getId());
            } catch (Exception e) {
                enrollment.setStatus(EnrollmentStatus.REJECTED);
                enrollmentRepository.save(enrollment);
                throw new RuntimeException("Ошибка: оплата не прошла. Запись отменена.");
            }
        } else {
            System.out.println("Курс бесплатный. Оплата не требуется.");
        }

        System.out.println("Студент " + studentName + " успешно записан на курс '" + course.getTitle() + "'.");
        return enrollment;
    }
}
