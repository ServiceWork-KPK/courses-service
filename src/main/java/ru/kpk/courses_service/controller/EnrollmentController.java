package ru.kpk.courses_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.kpk.courses_service.model.Enrollment;
import ru.kpk.courses_service.patterns.facade.EnrollmentFacade;
import ru.kpk.courses_service.service.EnrollmentService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {

    private final EnrollmentFacade enrollmentFacade;
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentFacade enrollmentFacade,
                                EnrollmentService enrollmentService) {
        this.enrollmentFacade = enrollmentFacade;
        this.enrollmentService = enrollmentService;
    }


    // Запись на курс через Facade
    @PostMapping
    public ResponseEntity<Enrollment> enroll(
            @RequestParam UUID userId,
            @RequestParam UUID courseId
    ) {
        return ResponseEntity.ok(enrollmentFacade.enroll(userId, courseId));
    }

    // Просмотр своих записей
    @GetMapping("/my")
    public ResponseEntity<List<Enrollment>> getMyEnrollments(
            @RequestParam UUID userId
    ) {
        return ResponseEntity.ok(enrollmentService.getUserEnrollments(userId));
    }

    // Оплата
    @PostMapping("/{id}/pay")
    public ResponseEntity<Enrollment> pay(@PathVariable UUID id) {
        return ResponseEntity.ok(enrollmentService.pay(id));
    }

    // Одобрение записи (админ)
    @PostMapping("/{id}/approve")
    public ResponseEntity<Enrollment> approve(@PathVariable UUID id) {
        return ResponseEntity.ok(enrollmentService.approve(id));
    }

    // Завершение курса
    @PostMapping("/{id}/complete")
    public ResponseEntity<Enrollment> complete(@PathVariable UUID id) {
        return ResponseEntity.ok(enrollmentService.complete(id));
    }
}
