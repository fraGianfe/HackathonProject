package it.unicam.hackhub.domain.invitation.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.user.model.User;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static it.unicam.hackhub.domain.invitation.model.Invitation.Status.*;
import static org.junit.jupiter.api.Assertions.*;

class InvitationTest {

    private final Team team = new Team("Hackers");
    private final User receiver = new User("mario@example.com", "password-hash");
    private final InvitationId id = new InvitationId(team, receiver);
    private final LocalDate date = LocalDate.of(2026, 11, 24);
    private final Invitation invitation = new Invitation(id, date);

    @Test
    void equalsAndHashCode_keepOneInvitationPerIdAcrossDatesAndStatuses() {
        InvitationId equivalentId = new InvitationId(new Team(team.getName()),
                new User(receiver.getEmail(), "other-hash"));
        Invitation duplicate = new Invitation(equivalentId, date.plusDays(1));
        Set<Invitation> invitations = new HashSet<>();
        assertTrue(invitations.add(invitation));

        invitation.accept();

        assertEquals(invitation, duplicate);
        assertEquals(invitation.hashCode(), duplicate.hashCode());
        assertFalse(invitations.add(duplicate));
        assertNotEquals(invitation, new Invitation(new InvitationId(new Team("Other"), receiver), date));
        assertSame(invitation, invitations.iterator().next());
    }

    @Test
    void constructor_createsPendingInvitationWithIdAndDate() {
        assertEquals(id, invitation.getInvitationId());
        assertEquals(date, invitation.getDate());
        assertEquals(PENDING, invitation.getStatus());
        assertThrows(NullPointerException.class, () -> new Invitation(null, date));
        assertThrows(NullPointerException.class, () -> new Invitation(id, null));
    }

    @Test
    void accept_addsReceiverAndCannotBeRepeatedAfterReceiverLeaves() {
        invitation.accept();

        assertEquals(ACCEPTED, invitation.getStatus());
        assertEquals(Set.of(receiver), team.getMembers());
        assertSame(team, receiver.getTeam().orElseThrow());

        assertTrue(team.removeMember(receiver));
        assertTerminalStatus(ACCEPTED);
        assertTrue(team.getMembers().isEmpty());
        assertTrue(receiver.getTeam().isEmpty());
    }

    @Test
    void denied_resolvesInvitationWithoutAddingReceiver() {
        invitation.denied();

        assertTerminalStatus(DENIED);
        assertTrue(team.getMembers().isEmpty());
        assertTrue(receiver.getTeam().isEmpty());
    }

    @Test
    void delete_resolvesInvitationWithoutAddingReceiver() {
        invitation.delete();

        assertTerminalStatus(DELETED);
        assertTrue(team.getMembers().isEmpty());
        assertTrue(receiver.getTeam().isEmpty());
    }

    @Test
    void accept_keepsInvitationPendingWhenTeamRejectsReceiver() {
        Team other = new Team("Other");
        assertTrue(other.addMember(receiver));

        assertThrows(IllegalStateException.class, invitation::accept);
        assertEquals(PENDING, invitation.getStatus());
        assertTrue(team.getMembers().isEmpty());
        assertSame(other, receiver.getTeam().orElseThrow());

        assertTrue(other.removeMember(receiver));
        invitation.accept();
        assertEquals(ACCEPTED, invitation.getStatus());
    }

    private void assertTerminalStatus(Invitation.Status expected) {
        assertEquals(expected, invitation.getStatus());
        assertThrows(IllegalStateException.class, invitation::accept);
        assertThrows(IllegalStateException.class, invitation::denied);
        assertThrows(IllegalStateException.class, invitation::delete);
        assertEquals(expected, invitation.getStatus());
    }
}
