package it.unicam.hackhub.domain;
package it.unicam.hackhub.application.invitation;

import it.unicam.hackhub.domain.hackathon.repository.HackathonRepository;
import it.unicam.hackhub.domain.invitation.model.Invitation;
import it.unicam.hackhub.domain.invitation.model.InvitationId;
import it.unicam.hackhub.domain.invitation.repository.InvitationRepository;
import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.team.repository.TeamRepository;
import it.unicam.hackhub.domain.user.model.User;
import it.unicam.hackhub.domain.user.repository.UserRepository;
import it.unicam.hackhub.domain.utils.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test di InvitationHandler.
 * Presupposti (da sistemare nel codice, vedi note): costruttore con i 4 repository nell'ordine dei campi,
 * userRepository.findAll(Iterable) al posto di findAllById, getter su Invitation/InvitationId.
 *
 * I test marcati "FALLISCE FINCHE'..." documentano due bug/decisioni: smettono di fallire quando li correggete.
 */
@ExtendWith(MockitoExtension.class)
class InvitationHandlerTest {

    private static final String INVITEE_EMAIL = "anna@mail.it";
    private static final String INVITER_EMAIL = "mario@mail.it";
    private static final String TEAM_NAME = "Team Alpha";

    @Mock private UserRepository userRepository;
    @Mock private TeamRepository teamRepository;
    @Mock private InvitationRepository invitationRepository;
    @Mock private HackathonRepository hackathonRepository;
    @Mock private User invitee;
    @Mock private User inviter;
    @Mock private Team team;

    @Captor private ArgumentCaptor<Iterable<Invitation>> invitationsCaptor;

    private InvitationHandler handler;

    @BeforeEach
    void setUp() {
        handler = new InvitationHandler(userRepository, teamRepository, invitationRepository, hackathonRepository);
    }

    private Invitation invitation() {
        return new Invitation(LocalDate.now(), team, invitee);
    }

    // =====================================================================
    // createInvitations (usato da "crea team")
    // =====================================================================

    @Test
    void createInvitations_listaNull_nonFaNulla() {
        handler.createInvitations(team, null);

        verifyNoInteractions(userRepository, invitationRepository);
    }

    @Test
    void createInvitations_listaVuota_nonFaNulla() {
        handler.createInvitations(team, List.of());

        verifyNoInteractions(userRepository, invitationRepository);
    }

    @Test
    void createInvitations_creaUnInvitoPerOgniUtenteTrovato() {
        User userA = mock(User.class);
        User userB = mock(User.class);
        List<String> invited = List.of("a@mail.it", "b@mail.it");
        when(userRepository.findAll(invited)).thenReturn(List.of(userA, userB));

        handler.createInvitations(team, invited);

        verify(invitationRepository).saveAll(invitationsCaptor.capture());
        List<InvitationId> ids = new ArrayList<>();
        invitationsCaptor.getValue().forEach(i -> ids.add(i.getId()));
        assertEquals(List.of(new InvitationId(team, userA), new InvitationId(team, userB)), ids);
    }

    // =====================================================================
    // inviteUser
    // =====================================================================

    @Test
    void inviteUser_emailNonValida_lanciaEccezioneENonSalva() {
        assertThrows(IllegalArgumentException.class,
                () -> handler.inviteUser("non-una-email", INVITER_EMAIL));

        verifyNoInteractions(invitationRepository);
    }

    @Test
    void inviteUser_ok_salvaUnInvito() {
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(userRepository.findById(INVITER_EMAIL)).thenReturn(Optional.of(inviter));
        when(inviter.getTeam()).thenReturn(team);
        when(invitationRepository.existsById(new InvitationId(team, invitee))).thenReturn(false);

        String result = handler.inviteUser(INVITEE_EMAIL, INVITER_EMAIL);

        assertEquals("Invitation saved", result);
        verify(invitationRepository).save(any(Invitation.class));
    }

    @Test
    void inviteUser_invitoGiaEsistente_lanciaEccezioneENonSalva() {
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(userRepository.findById(INVITER_EMAIL)).thenReturn(Optional.of(inviter));
        when(inviter.getTeam()).thenReturn(team);
        when(invitationRepository.existsById(new InvitationId(team, invitee))).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> handler.inviteUser(INVITEE_EMAIL, INVITER_EMAIL));

        verify(invitationRepository, never()).save(any());
    }

    @Test
    void inviteUser_invitatoNonTrovato_lanciaEccezione() {
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> handler.inviteUser(INVITEE_EMAIL, INVITER_EMAIL));

        verifyNoInteractions(invitationRepository);
    }

    /** FALLISCE FINCHE' inviteUser non controlla che chi invita abbia un team (oggi crea un invito con team null). */
    @Test
    void inviteUser_invitanteSenzaTeam_lanciaEccezione() {
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(userRepository.findById(INVITER_EMAIL)).thenReturn(Optional.of(inviter));
        when(inviter.getTeam()).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> handler.inviteUser(INVITEE_EMAIL, INVITER_EMAIL));

        verify(invitationRepository, never()).save(any());
    }

    // =====================================================================
    // acceptInvitation
    // =====================================================================

    @Test
    void acceptInvitation_ok_aggiungeAlTeamEEliminaLInvito() {
        Invitation invitation = invitation();
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(teamRepository.findById(TEAM_NAME)).thenReturn(Optional.of(team));
        when(invitationRepository.findById(new InvitationId(team, invitee))).thenReturn(Optional.of(invitation));
        when(hackathonRepository.inActiveHackathon(team)).thenReturn(false);

        String result = handler.acceptInvitation(INVITEE_EMAIL, TEAM_NAME);

        assertEquals("Invito accettato!", result);
        verify(team).addMember(invitee);
        verify(invitee).setTeam(team);
        verify(invitationRepository).delete(invitation);
    }

    /** FALLISCE FINCHE' accept non assegna il ruolo: oggi solo il creatore diventa TEAMMATE, gli invitati restano UNASSIGNED. */
    @Test
    void acceptInvitation_ok_assegnaRuoloTeammate() {
        Invitation invitation = invitation();
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(teamRepository.findById(TEAM_NAME)).thenReturn(Optional.of(team));
        when(invitationRepository.findById(new InvitationId(team, invitee))).thenReturn(Optional.of(invitation));
        when(hackathonRepository.inActiveHackathon(team)).thenReturn(false);

        handler.acceptInvitation(INVITEE_EMAIL, TEAM_NAME);

        verify(invitee).setRole(Role.TEAMMATE);
    }

    @Test
    void acceptInvitation_teamInHackathonAttivo_lanciaEccezioneENonModificaNulla() {
        Invitation invitation = invitation();
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(teamRepository.findById(TEAM_NAME)).thenReturn(Optional.of(team));
        when(invitationRepository.findById(new InvitationId(team, invitee))).thenReturn(Optional.of(invitation));
        when(hackathonRepository.inActiveHackathon(team)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> handler.acceptInvitation(INVITEE_EMAIL, TEAM_NAME));

        verify(team, never()).addMember(any());
        verify(invitationRepository, never()).delete(any());
    }

    @Test
    void acceptInvitation_invitoNonTrovato_lanciaEccezione() {
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(teamRepository.findById(TEAM_NAME)).thenReturn(Optional.of(team));
        when(invitationRepository.findById(new InvitationId(team, invitee))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> handler.acceptInvitation(INVITEE_EMAIL, TEAM_NAME));

        verify(invitationRepository, never()).delete(any());
    }

    @Test
    void acceptInvitation_utenteNonTrovato_lanciaEccezione() {
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> handler.acceptInvitation(INVITEE_EMAIL, TEAM_NAME));
    }

    @Test
    void acceptInvitation_teamNonTrovato_lanciaEccezione() {
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(teamRepository.findById(TEAM_NAME)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> handler.acceptInvitation(INVITEE_EMAIL, TEAM_NAME));
    }

    // =====================================================================
    // declineInvitation
    // =====================================================================

    @Test
    void declineInvitation_ok_eliminaLInvitoSenzaModificareIlTeam() {
        Invitation invitation = invitation();
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(teamRepository.findById(TEAM_NAME)).thenReturn(Optional.of(team));
        when(invitationRepository.findById(new InvitationId(team, invitee))).thenReturn(Optional.of(invitation));

        String result = handler.declineInvitation(INVITEE_EMAIL, TEAM_NAME);

        assertEquals("Invitation deleted", result);
        verify(invitationRepository).delete(invitation);
        verify(team, never()).addMember(any());
        verify(invitee, never()).setTeam(any());
    }

    @Test
    void declineInvitation_invitoNonTrovato_lanciaEccezione() {
        when(userRepository.findById(INVITEE_EMAIL)).thenReturn(Optional.of(invitee));
        when(teamRepository.findById(TEAM_NAME)).thenReturn(Optional.of(team));
        when(invitationRepository.findById(new InvitationId(team, invitee))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> handler.declineInvitation(INVITEE_EMAIL, TEAM_NAME));

        verify(invitationRepository, never()).delete(any());
    }
}
