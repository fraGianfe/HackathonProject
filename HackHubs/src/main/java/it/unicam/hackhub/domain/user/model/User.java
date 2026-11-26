package it.unicam.hackhub.domain.user.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.utils.Role;

import java.util.Objects;
import java.util.Optional;

public class User {

private String name;
private  String email;
private  String password;
private Role role = Role.UNASSIGNED;
private Team team;

    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getEmail() { return email; }
    public String getPassword() { return password; }


    public boolean isInTeam() { return this.team != null; }

    @Override
    public boolean equals(Object o) {
        return o instanceof User user && Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() { return Objects.hash(email); }

}
