package it.unicam.hackhub.domain.team.model;

import it.unicam.hackhub.domain.user.model.User;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TeamTest {

    private final Team team = new Team("Hackers");
    private final User member = new User("mario@example.com", "password-hash");

    @Test
    void equalsAndHashCode_useNameAndRemainStableWhenMembershipChanges() {
        Team sameName = new Team(team.getName());
        Set<Team> teams = new HashSet<>();
        assertTrue(teams.add(team));

        assertTrue(team.addMember(member));

        assertEquals(team, sameName);
        assertEquals(team.hashCode(), sameName.hashCode());
        assertFalse(teams.add(sameName));
        assertNotEquals(team, new Team("hackers"));
        assertFalse(sameName.removeMember(member));
        assertSame(team, member.getTeam().orElseThrow());
    }

    @Test
    void equals_keepsUnnamedTeamsDistinct() {
        Team unnamed = new Team();

        assertEquals(unnamed, unnamed);
        assertNotEquals(unnamed, new Team());
        assertNotEquals(unnamed, team);
    }

    @Test
    void addAndRemoveMember_updateBothSides() {
        assertTrue(team.addMember(member));
        assertEquals(Set.of(member), team.getMembers());
        assertSame(team, member.getTeam().orElseThrow());

        assertTrue(team.removeMember(member));
        assertFalse(team.removeMember(member));
        assertTrue(team.getMembers().isEmpty());
        assertTrue(member.getTeam().isEmpty());
    }

    @Test
    void addMember_rejectsNullAndDuplicateEmails() {
        assertFalse(team.addMember(null));
        assertTrue(team.addMember(member));
        assertFalse(team.addMember(member));

        User sameEmail = new User(member.getEmail(), "other-hash");
        assertFalse(team.addMember(sameEmail));
        assertFalse(team.removeMember(sameEmail));
        assertTrue(sameEmail.getTeam().isEmpty());
        assertSame(member, team.getMembers().iterator().next());
    }

    @Test
    void addMember_rejectsMembershipInAnotherTeam() {
        Team other = new Team("Other");
        assertTrue(other.addMember(member));

        assertFalse(team.addMember(member));
        assertThrows(IllegalStateException.class, () -> member.setTeam(team));
        assertTrue(team.getMembers().isEmpty());
        assertEquals(Set.of(member), other.getMembers());
        assertSame(other, member.getTeam().orElseThrow());
    }

    @Test
    void getMembers_returnsAnUnmodifiableSnapshot() {
        assertTrue(team.addMember(member));
        Set<User> snapshot = team.getMembers();

        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertTrue(team.removeMember(member));
        assertEquals(Set.of(member), snapshot);
        assertTrue(team.getMembers().isEmpty());
    }
}
