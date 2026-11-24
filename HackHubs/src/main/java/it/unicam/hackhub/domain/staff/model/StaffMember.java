package it.unicam.hackhub.domain.staff.model;

public abstract class StaffMember {
    private String name;
    private String email;
    private String password;
    public StaffMember(String name, String email, String password) {}

    public String getEmail() { return email; }
    }

