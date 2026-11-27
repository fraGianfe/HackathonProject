package it.unicam.hackhub.domain.user.model;

import it.unicam.hackhub.domain.team.model.Team;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void constructor_preservesEmailNameAndPasswordHash() {
        User user = new User("mario@example.com", "password-hash", "Mario");

        assertEquals("mario@example.com", user.getEmail());
        assertEquals("password-hash", user.getPasswordHash());
        assertEquals("Mario", user.getName());
    }

    @Test
    void equalsAndHashCode_useOnlyTheStoredEmail() {
        User user = new User("mario@example.com", "first-hash", "Mario");
        User sameEmail = new User("mario@example.com", "other-hash", "Other name");

        assertEquals(user, sameEmail);
        assertEquals(sameEmail, user);
        assertEquals(user.hashCode(), sameEmail.hashCode());
        assertNotEquals(user, new User("paola@example.com", "first-hash", "Mario"));
        assertNotEquals(user, new User("Mario@example.com", "first-hash", "Mario"));
    }

    @Test
    void setTeam_joinsAndLeavesThroughTheUser() {
        User user = new User("mario@example.com", "password-hash");
        Team team = new Team("Hackers");

        assertTrue(user.getTeam().isEmpty());
        assertFalse(user.isTeamMember());

        user.setTeam(team);

        assertSame(team, user.getTeam().orElseThrow());
        assertTrue(user.isTeamMember());
        assertTrue(team.getMembers().contains(user));

        user.setTeam(null);

        assertTrue(user.getTeam().isEmpty());
        assertFalse(user.isTeamMember());
        assertTrue(team.getMembers().isEmpty());
    }
}
