package it.unicam.hackhub.application.invitation;

import it.unicam.hackhub.application.dto.response.InvitationResponse;
import it.unicam.hackhub.domain.team.model.Team;

import java.util.List;

public interface IInvitationHandler {

    /**
     * Invita un utente a entrare nel Team
     * @param userId email dell'invitato
     * @param teamName nome Team ospite
     * @return un messaggio di successo o meno
     */
    String inviteUser(String userId, String teamName);

    /**
     * Accetta l'invito
     * @param userId email dell'invitato
     * @param teamName nome Team ospite
     * @return un messaggio di successo o meno
     */
    String acceptInvitation(String userId, String teamName);

    /**
     * Declina l'invito
     * @param userId email dell'invitato
     * @param teamName nome Team ospite
     * @return un messaggio di successo o meno
     */
    String declineInvitation(String userId, String teamName);

    /**
     * Fornisce l'elenco degli inviti ricevuti di un determinato utente.
     * @param userId identificativo dell'utente
     * @return la lista degli inviti
     */
    List<InvitationResponse> getInvitations(String userId);

    /**
     * Crea un insieme di inviti
     * @param team ospite
     * @param invitedUsers lista dei utenti da invitare
     */
    void createInvitations(Team team, List<String> invitedUsers);

}
