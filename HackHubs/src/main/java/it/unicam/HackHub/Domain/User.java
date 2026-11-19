package it.unicam.HackHub.Domain;

public class User {

private final String email;
private final String passwordHash;
private String name;
private String role;

    public User(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
    }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }




}
