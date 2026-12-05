package ru.kpk.courses_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kpk.courses_service.model.Course;

import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
}
