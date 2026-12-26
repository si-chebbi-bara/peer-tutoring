package com.bara.peertutoring.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.User;
import com.bara.peertutoring.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mindrot.jbcrypt.BCrypt;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for AuthService: password hashing, duplicate emails, login. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @InjectMocks AuthService service;

    @Test
    void passwordIsStoredAsBcryptHashNeverAsPlainText() {
        User u = service.register("New@Test.com ", "Secret123!", " New User ", Role.STUDENT);
        assertNotEquals("Secret123!", u.getPasswordHash());
        assertTrue(u.getPasswordHash().startsWith("$2a$12$"));
        assertTrue(BCrypt.checkpw("Secret123!", u.getPasswordHash()));
        assertEquals("new@test.com", u.getEmail());   // trimmed and lower-cased
        verify(userRepository).save(u);
    }

    @Test
    void duplicateEmailGivesAFieldError() {
        when(userRepository.findByEmail("a@test.com")).thenReturn(new User("a@test.com", "h", "A", Role.STUDENT));
        FieldErrorsException e = assertThrows(FieldErrorsException.class,
                () -> service.register("a@test.com", "Secret123!", "A", Role.STUDENT));
        assertTrue(e.getErrors().containsKey("email"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void nobodyCanRegisterAsAdmin() {
        assertThrows(ValidationException.class,
                () -> service.register("x@test.com", "Secret123!", "X", Role.ADMIN));
    }

    @Test
    void shortPasswordIsRejected() {
        assertThrows(ValidationException.class,
                () -> service.register("x@test.com", "short", "X", Role.STUDENT));
    }

    @Test
    void loginWithRightPasswordReturnsTheUser() {
        User stored = new User("a@test.com", BCrypt.hashpw("Secret123!", BCrypt.gensalt(4)), "A", Role.STUDENT);
        when(userRepository.findByEmail("a@test.com")).thenReturn(stored);
        assertSame(stored, service.login(" A@test.com", "Secret123!"));
    }

    @Test
    void wrongPasswordAndUnknownEmailBothReturnNull() {
        User stored = new User("a@test.com", BCrypt.hashpw("Secret123!", BCrypt.gensalt(4)), "A", Role.STUDENT);
        when(userRepository.findByEmail("a@test.com")).thenReturn(stored);
        assertNull(service.login("a@test.com", "wrong"));
        assertNull(service.login("nobody@test.com", "Secret123!"));   // same result: no user enumeration
    }
}
