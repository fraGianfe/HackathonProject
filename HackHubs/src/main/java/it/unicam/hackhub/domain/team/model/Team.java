package it.unicam.hackhub.domain.team.model;

import it.unicam.hackhub.domain.user.model.User;

import java.util.HashSet;
import java.util.Set;

public class Team {
    private final String name;
    private final Set<User> members = new HashSet<>();

    public Team() {
        this(null);
    }

    public Team(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    public synchronized Set<User> getMembers() {
        return Set.copyOf(members);
    }

    public boolean addMember(User user) {
        if (user == null) {
            return false;
        }

        // Membership changes always lock the user before the team.
        synchronized (user) {
            synchronized (this) {
                if (user.isTeamMember() || !members.add(user)) {
                    return false;
                }
                user.updateTeam(this);
                return true;
            }
        }
    }

    public boolean removeMember(User user) {
        if (user == null) {
            return false;
        }

        synchronized (user) {
            synchronized (this) {
                if (user.getTeam().orElse(null) != this || !members.remove(user)) {
                    return false;
                }
                user.updateTeam(null);
                return true;
            }
        }
    }

    @Override
    public final boolean equals(Object other) {
        return this == other || (other instanceof Team team && name != null && name.equals(team.name));
    }

    @Override
    public final int hashCode() {
        return name == null ? System.identityHashCode(this) : name.hashCode();
    }
}
