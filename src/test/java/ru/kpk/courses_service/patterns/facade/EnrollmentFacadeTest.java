package ru.kpk.courses_service.patterns.facade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnrollmentFacadeTest {

    @Mock
    private SeatChecker seatChecker;

    @Mock
    private EnrollmentCreator enrollmentCreator;

    @Mock
    private PaymentSystem paymentSystem;

    private EnrollmentFacade enrollmentFacade;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        enrollmentFacade = new EnrollmentFacade(seatChecker, enrollmentCreator, paymentSystem);
    }

    // Успешная запись (платный курс)
    @Test
    void enroll_Success_ShouldCreateAndPay() {
        // Arrange
        when(seatChecker.hasAvailableSeats("Java")).thenReturn(true);
        doNothing().when(enrollmentCreator).createEnrollment("Иван", "Java");
        doNothing().when(paymentSystem).processPayment("Иван", "Java", 1000.0);

        // Act
        enrollmentFacade.enroll("Иван", "Java", true, 1000.0);

        // Assert: проверяем, что все методы были вызваны
        verify(enrollmentCreator, times(1)).createEnrollment("Иван", "Java");
        verify(paymentSystem, times(1)).processPayment("Иван", "Java", 1000.0);
    }

    // Нет свободных мест
    @Test
    void enroll_NoSeats_ShouldNotCreateEnrollment() {
        when(seatChecker.hasAvailableSeats("Java")).thenReturn(false);
        enrollmentFacade.enroll("Иван", "Java", true, 1000.0);
        verify(enrollmentCreator, never()).createEnrollment(any(), any());
        verify(paymentSystem, never()).processPayment(any(), any(), anyDouble());
    }

    // Ошибка при создании записи
    @Test
    void enroll_CreationFails_ShouldNotPay() {
        when(seatChecker.hasAvailableSeats("Java")).thenReturn(true);
        doThrow(new RuntimeException("DB Error")).when(enrollmentCreator).createEnrollment("Иван", "Java");
        enrollmentFacade.enroll("Иван", "Java", true, 1000.0);
        verify(paymentSystem, never()).processPayment(any(), any(), anyDouble());
    }

    // Бесплатный курс (оплата не вызывается)
    @Test
    void enroll_FreeCourse_ShouldNotPay() {
        when(seatChecker.hasAvailableSeats("Java")).thenReturn(true);
        enrollmentFacade.enroll("Иван", "Java", false, 0.0);
        verify(paymentSystem, never()).processPayment(any(), any(), anyDouble());
    }
}
