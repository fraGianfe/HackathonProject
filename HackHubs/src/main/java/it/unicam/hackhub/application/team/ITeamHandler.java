package it.unicam.hackhub.application.team;

import java.util.List;

public interface ITeamHandler {

    /**
     * Crea un nuovo team con nome e creatore(TeamLeader)
     * Una lista di utenti possono essere invitati al team.
     *
     * @param userId l'utente che crea il team (Leader)
     * @param teamName nome del team
     * @param invitedUsers lista di utenti da invitare
     * @return un messaggio che indica la riuscita o meno
     */


String createTeam(String userId, String teamName, List<String> invitedUsers);


    /**
     * Per registrare un team ad un hackathon
     *
     * @param teamName il nome del team da registrare
     * @param hackathonId codice dell'hackathon
     * @return un messaggio che indica la riuscita o meno
     */
    String registerTeam(String teamName, Long hackathonId);

}
