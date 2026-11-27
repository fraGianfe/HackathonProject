package it.unicam.hackhub.domain.user.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.utils.Role;

import java.util.Objects;
import java.util.Optional;

public class User {

    private final String email;
    private final String passwordHash;
    private String name;
    private Role role = Role.UNASSIGNED;
    private Team team;

    public User(String email, String passwordHash) {
        this(email, passwordHash, null);
    }

    public User(String email, String passwordHash, String name) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
    }

    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }

    public String getName() { return name; }

    public void setName(String name) {
        this.name = name;
    }

    public synchronized Optional<Team> getTeam() { return Optional.ofNullable(team); }
    public synchronized boolean isTeamMember() { return team != null; }

    public synchronized void setTeam(Team team) {
        if (this.team == team) {
            return;
        }
        if (team == null) {
            this.team.removeMember(this);
        } else if (!team.addMember(this)) {
            throw new IllegalStateException("User cannot join this team");
        }
    }

    /** Synchronizes this user after the owning team has updated its member set. */
    public final synchronized void updateTeam(Team team) {
        if (this.team == team) {
            return;
        }
        if (team == null) {
            if (isListedIn(this.team)) {
                throw new IllegalStateException("Team must remove the user first");
            }
        } else if (this.team != null || !isListedIn(team)) {
            throw new IllegalStateException("Team must add the unassigned user first");
        }
        this.team = team;
    }

    private boolean isListedIn(Team team) {
        return team.getMembers().stream().anyMatch(member -> member == this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof User user)) {
            return false;
        }
        return Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(email);
    }
}
