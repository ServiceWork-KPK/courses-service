package ru.kpk.courses_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kpk.courses_service.model.Enrollment;
import ru.kpk.courses_service.model.EnrollmentStatus;

import java.util.List;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
    // Проверка, не записан ли уже пользователь
    boolean existsByUserIdAndCourseId(UUID userId, UUID courseId);

    // Подсчёт мест
    long countByCourseIdAndStatus(UUID courseId, EnrollmentStatus status);

    // Просмотр "моих курсов"
    List<Enrollment> findAllByUserId(UUID userId);
}
