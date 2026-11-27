package it.unicam.hackhub.application.test;
import it.unicam.hackhub.application.user.IUserRegistrationHandler;
import it.unicam.hackhub.application.user.UserRegistrationHandler;
import it.unicam.hackhub.domain.user.repository.UserRepository;
import it.unicam.hackhub.domain.user.model.User;
import it.unicam.hackhub.domain.user.InvalidCredentialsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class UserRegistrationHandlerTest {

    private UserRepository repository;
    private IUserRegistrationHandler handler;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        handler = new UserRegistrationHandler(repository);
    }

    // ---------- caso felice ----------

    @Test
    void registerUser_validData_savesUser() {
        User user = handler.registerUser("mario@example.com", "password123");

        assertEquals("mario@example.com", user.getEmail());
        assertTrue(repository.findByEmail("mario@example.com").isPresent());
    }

    @Test
    void registerUser_normalizesEmail() {
        handler.registerUser("  Mario@Example.COM ", "password123");

        assertTrue(repository.findByEmail("mario@example.com").isPresent());
    }

    @Test
    void registerUser_doesNotStorePasswordInClear() {
        User user = handler.registerUser("mario@example.com", "password123");

        assertNotEquals("password123", user.getPasswordHash());
    }

    // ---------- primo break: dati non validi ----------

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void registerUser_missingEmail_throws(String email) {
        assertThrows(InvalidCredentialsException.class,
                () -> handler.registerUser(email, "password123"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"mario", "mario@", "@example.com", "mario@example", "mario@@example.com", "ma rio@example.com"})
    void registerUser_invalidEmailFormat_throws(String email) {
        InvalidCredentialsException ex = assertThrows(InvalidCredentialsException.class,
                () -> handler.registerUser(email, "password123"));

        assertEquals("Formato email non valido", ex.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"1234567"})
    void registerUser_invalidPassword_throws(String password) {
        assertThrows(InvalidCredentialsException.class,
                () -> handler.registerUser("mario@example.com", password));
    }

    @Test
    void registerUser_invalidData_doesNotSaveAnything() {
        assertThrows(InvalidCredentialsException.class,
                () -> handler.registerUser("non-una-email", "password123"));

        assertTrue(repository.findByEmail("non-una-email").isEmpty());
    }

    // ---------- secondo break: email già usata ----------

    @Test
    void registerUser_emailAlreadyUsed_throws() {
        handler.registerUser("mario@example.com", "password123");

        assertThrows(EmailAlreadyUsedException.class,
                () -> handler.registerUser("mario@example.com", "altraPassword1"));
    }

    @Test
    void registerUser_emailAlreadyUsedWithDifferentCase_throws() {
        handler.registerUser("mario@example.com", "password123");

        assertThrows(EmailAlreadyUsedException.class,
                () -> handler.registerUser("MARIO@example.com", "password123"));
    }

    @Test
    void registerUser_emailAlreadyUsed_keepsOriginalUser() {
        User first = handler.registerUser("mario@example.com", "password123");

        assertThrows(EmailAlreadyUsedException.class,
                () -> handler.registerUser("mario@example.com", "altraPassword1"));

        assertEquals(first.getPasswordHash(),
                repository.findByEmail("mario@example.com").orElseThrow().getPasswordHash());
    }
}