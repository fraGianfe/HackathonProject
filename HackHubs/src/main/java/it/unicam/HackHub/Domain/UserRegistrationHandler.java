package it.unicam.HackHub.Domain;

public class UserRegistrationHandler implements IUserRegistrationHandler {
    private final UserRepository  userRepository;

    public UserRegistrationHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User registerUser(String email, String password) {
        validate(email, password);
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

    private String hash(String password) { /* vedi nota sotto */ return password; }



}
