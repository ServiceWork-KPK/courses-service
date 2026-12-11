package ru.kpk.courses_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kpk.courses_service.dto.CourseRequest;
import ru.kpk.courses_service.model.Course;
import ru.kpk.courses_service.model.CourseStatus;
import ru.kpk.courses_service.repository.CourseRepository;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    // Успешное создание курса
    @Test
    void createCourse_Success() {
        CourseRequest request = new CourseRequest();
        request.setTitle("Java");
        request.setPrice(BigDecimal.valueOf(5000));
        request.setDuration(40);
        request.setStatus("PUBLISHED");

        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        Course course = courseService.createCourse(UUID.randomUUID(), request);

        assertNotNull(course);
        assertEquals("Java", course.getTitle());
        assertEquals(CourseStatus.PUBLISHED, course.getStatus());
        verify(courseRepository).save(any(Course.class));
    }

    // Пустое название
    @Test
    void createCourse_EmptyTitle_ThrowsException() {
        CourseRequest request = new CourseRequest();
        request.setTitle("");
        request.setPrice(BigDecimal.valueOf(5000));
        request.setDuration(40);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> courseService.createCourse(UUID.randomUUID(), request));
        assertEquals("Название курса не может быть пустым", ex.getMessage());
        verify(courseRepository, never()).save(any());
    }

    // Отрицательная цена
    @Test
    void createCourse_NegativePrice_ThrowsException() {
        CourseRequest request = new CourseRequest();
        request.setTitle("Java");
        request.setPrice(BigDecimal.valueOf(-100));
        request.setDuration(40);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> courseService.createCourse(UUID.randomUUID(), request));
        assertEquals("Цена не может быть отрицательной", ex.getMessage());
        verify(courseRepository, never()).save(any());
    }

    // Нулевая длительность
    @Test
    void createCourse_ZeroDuration_ThrowsException() {
        CourseRequest request = new CourseRequest();
        request.setTitle("Java");
        request.setPrice(BigDecimal.valueOf(5000));
        request.setDuration(0);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> courseService.createCourse(UUID.randomUUID(), request));
        assertEquals("Длительность должна быть положительной", ex.getMessage());
        verify(courseRepository, never()).save(any());
    }
}