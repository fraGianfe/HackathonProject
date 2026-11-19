package it.unicam.HackHub.Domain;
import java.util.regex.Pattern;

import static it.unicam.HackHub.Domain.UserRegistrationHandler.EMAIL_PATTERN;

public interface IUserRegistrationHandler {
    User registerUser(String email, String password);

    private void validate(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new InvalidCredentialsException("L'email è obbligatoria");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new InvalidCredentialsException("Formato email non valido");
        }
        if (password == null || password.length() < 8) {
            throw new InvalidCredentialsException("La password deve avere almeno 8 caratteri");
        }

    }

}

