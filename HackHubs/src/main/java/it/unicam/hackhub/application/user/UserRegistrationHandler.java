package it.unicam.hackhub.application.user;

import it.unicam.hackhub.domain.user.InvalidCredentialsException;
import it.unicam.hackhub.domain.user.repository.UserRepository;
import it.unicam.hackhub.domain.user.model.User;

import java.util.regex.Pattern;

public class UserRegistrationHandler implements IUserRegistrationHandler {
    private final UserRepository userRepository;


    static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");


    public UserRegistrationHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User registerUser(String email, String password) {
        validate(email, password);
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            throw new InvalidCredentialsException(email);
        }

        User user = new User(email, hash(password));
        return userRepository.save(user);
    }

    private void validate(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new InvalidCredentialsException("Email o password non valide");
        }
    }

    private String hash(String password) { return password; }



}
