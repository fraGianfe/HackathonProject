package it.unicam.hackhub.domain.invitation.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.user.model.User;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InvitationIdTest {

    private final Team team = new Team("Hackers");
    private final User receiver = new User("mario@example.com", "password-hash");

    @Test
    void equalsAndHashCode_useTeamNameAndReceiverEmail() {
        InvitationId id = new InvitationId(team, receiver);
        InvitationId equivalent = new InvitationId(new Team(team.getName()), receiver);

        assertEquals(id, equivalent);
        assertEquals(id.hashCode(), equivalent.hashCode());
        assertNotEquals(id, new InvitationId(new Team("Other"), receiver));
        assertNotEquals(id, new InvitationId(team, new User("paola@example.com", "password-hash")));
    }

    @Test
    void hashKey_remainsStableAfterReceiverAndTeamChange() {
        InvitationId id = new InvitationId(team, receiver);
        Map<InvitationId, String> values = new HashMap<>();
        values.put(id, "invitation");

        receiver.setName("Mario");
        assertTrue(team.addMember(receiver));

        InvitationId equivalent = new InvitationId(new Team(team.getName()),
                new User(receiver.getEmail(), "other-hash"));
        assertEquals("invitation", values.get(equivalent));
    }

    @Test
    void constructor_rejectsEitherNullComponent() {
        assertThrows(NullPointerException.class, () -> new InvitationId(null, receiver));
        assertThrows(NullPointerException.class, () -> new InvitationId(team, null));
    }
}
