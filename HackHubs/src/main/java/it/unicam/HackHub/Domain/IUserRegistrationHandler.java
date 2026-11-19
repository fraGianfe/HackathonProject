package it.unicam.HackHub.Domain;
import java.util.regex.Pattern;

public interface IUserRegistrationHandler {
    User registerUser(String email, String password);

    static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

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

