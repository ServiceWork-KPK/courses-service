package ru.kpk.courses_service.patterns.observer;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ru.kpk.courses_service.patterns.builder.Certificate;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Component
public class CertificateObserver implements CourseObserver {
    @Override
    @EventListener
    public void onCourseCompleted(CourseCompletedEvent event) {
        System.out.println("[Сертификат] Начинаем генерацию сертификата для студента" +
                event.getStudentName() + "...");

        Certificate certificate = new Certificate.Builder()
                .setStudentName(event.getStudentName())
                .setCourseTitle(event.getCourseTitle())
                .setCertificateNumber("kpk-" + UUID.randomUUID().toString()
                        .substring(0,8).toUpperCase())
                .setIssueDate(LocalDateTime.now())
                .build();

        System.out.println("[Сертификат] PDF-сертификат о прохождении курса успешно сформирован. ");
        System.out.println("  - Студент: " + certificate.getStudentName());
        System.out.println("  - Курс: " + certificate.getCourseTitle());
        System.out.println("  - Номер: " + certificate.getCertificateNumber());
        System.out.println("  - Дата: " + certificate.getIssueDate());
        // TODO: вызов сервиса для генерации PDF-файла и сохранение метаданных в таблицу Certificate.
    }
}
