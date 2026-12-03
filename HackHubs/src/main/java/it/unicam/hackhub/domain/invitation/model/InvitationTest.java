package it.unicam.hackhub.domain.invitation.model;

package it.unicam.hackhub.domain.invitation.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static sun.java2d.cmm.ProfileDataVerifier.verify;

class InvitationTest {

    private Team team;
    private User invitee;
    private Invitation invitation;

    @BeforeEach
    void setUp() {
        team = mock(Team.class);
        invitee = mock(User.class);
        invitation = new Invitation(LocalDate.now(), team, invitee);
    }

    @Test
    void accept_utenteLibero_vieneAggiuntoAlTeamEIlTeamAssegnatoAllUtente() {
        when(invitee.isInTeam()).thenReturn(false);

        invitation.accept();

        verify(team).addMember(invitee);
        verify(invitee).setTeam(team);
    }

    @Test
    void accept_utenteGiaInUnTeam_lanciaEccezioneENonModificaNulla() {
        when(invitee.isInTeam()).thenReturn(true);

        assertThrows(RuntimeException.class, () -> invitation.accept());

        verify(team, never()).addMember(any());
        verify(invitee, never()).setTeam(any());
    }
}
