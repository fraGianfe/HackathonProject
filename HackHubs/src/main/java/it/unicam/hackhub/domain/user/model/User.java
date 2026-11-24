package it.unicam.hackhub.domain.user.model;

import it.unicam.hackhub.domain.team.model.Team;

import java.util.Optional;

public class User {

private final String email;
private final String passwordHash;
private String name;
private String role;
private Team team;

    public User(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }

    public Optional<Team> getTeam() { return Optional.ofNullable(team); }
    public boolean isTeamMember() { return team != null; }


}
