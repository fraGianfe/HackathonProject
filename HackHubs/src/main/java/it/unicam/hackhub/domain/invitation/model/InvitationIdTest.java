package it.unicam.hackhub.domain.invitation.model;
package it.unicam.hackhub.domain.invitation.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.user.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/** Presuppone il costruttore InvitationId(Team, User). */
class InvitationIdTest {

    @Test
    void equalsEHashCode_stessiTeamEInvitato_sonoUguali() {
        Team team = mock(Team.class);
        User invitee = mock(User.class);

        InvitationId a = new InvitationId(team, invitee);
        InvitationId b = new InvitationId(team, invitee);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_invitatoDiverso_nonSonoUguali() {
        Team team = mock(Team.class);

        InvitationId a = new InvitationId(team, mock(User.class));
        InvitationId b = new InvitationId(team, mock(User.class));

        assertNotEquals(a, b);
    }

    @Test
    void equals_teamDiverso_nonSonoUguali() {
        User invitee = mock(User.class);

        InvitationId a = new InvitationId(mock(Team.class), invitee);
        InvitationId b = new InvitationId(mock(Team.class), invitee);

        assertNotEquals(a, b);
    }
}