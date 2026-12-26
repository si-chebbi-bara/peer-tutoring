package com.bara.peertutoring.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bara.peertutoring.TestData;
import com.bara.peertutoring.dto.RegisterForm;
import com.bara.peertutoring.dto.SessionRequest;
import com.bara.peertutoring.entity.Role;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Bean Validation: InputChecker turns annotation violations into a field -> message map. */
class InputCheckerTest {

    static ValidatorFactory factory;
    InputChecker checker;

    @BeforeAll
    static void startValidator() {
        factory = Validation.buildDefaultValidatorFactory();   // the real Hibernate Validator engine
    }

    @AfterAll
    static void stopValidator() {
        factory.close();
    }

    @BeforeEach
    void setUp() {
        checker = new InputChecker();
        TestData.setField(checker, "validator", factory.getValidator());   // what @Inject does in the server
    }

    @Test
    void validRegisterFormPasses() {
        assertDoesNotThrow(() -> checker.check(new RegisterForm("Ann", "ann@test.com", "Secret123!", Role.STUDENT)));
    }

    @Test
    void everyBadFieldGetsItsOwnMessage() {
        FieldErrorsException e = assertThrows(FieldErrorsException.class,
                () -> checker.check(new RegisterForm("", "not-an-email", "short", null)));
        Map<String, String> errors = e.getErrors();
        assertEquals(4, errors.size());
        assertTrue(errors.keySet().containsAll(java.util.List.of("fullName", "email", "password", "role")));
    }

    @Test
    void badDateFormatInSessionRequest() {
        FieldErrorsException e = assertThrows(FieldErrorsException.class,
                () -> checker.check(new SessionRequest(1L, 1L, "10/01/2027", "10:00", "11:00")));
        assertEquals("Date must look like 2027-01-10.", e.getErrors().get("date"));
    }

    @Test
    void missingBodyIsRejected() {
        ValidationException e = assertThrows(ValidationException.class, () -> checker.check(null));
        assertEquals("Request body is required.", e.getMessage());
    }
}
