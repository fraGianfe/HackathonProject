package it.unicam.hackhub.application.team;

import it.unicam.hackhub.application.invitation.InvitationHandler;
import it.unicam.hackhub.application.team.ITeamHandler;
import it.unicam.hackhub.domain.hackathon.model.Hackathon;
import it.unicam.hackhub.domain.hackathon.repository.HackathonRepository;
import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.team.repository.TeamRepository;
import it.unicam.hackhub.domain.user.model.User;
import it.unicam.hackhub.domain.user.repository.UserRepository;
import it.unicam.hackhub.domain.utils.Role;

import java.util.List;

public class TeamHandler implements ITeamHandler {


    private final TeamRepository teamRepository;
    private final HackathonRepository hackathonRepository;
    private final UserRepository userRepository;
    private final InvitationHandler InvitationHandler

    @Override
    public String createTeam(String userId, String teamName, List<String> invitedUsers) {
        User user  = userRepository.findById(userId).orElse(null);
        this.validateTeamCreation(teamName, user);
        Team team = new Team(teamName, user);

        Team teamSaved = this.teamRepository.save(team);
        user.setTeam(teamSaved);
        user.setRole(Role.TEAMMATE);
        userRepository.save(user);

        InvitationHandler.createInvitations(teamSaved, invitedUsers);

        return "Team created";
    }

    @Override
    public String registerTeam(String teamMember, Long hackathonId) {

        Team team = getUser(teamMember).getTeam();
        Hackathon hackathon = hackathonRepository.findById(hackathonId).orElse(null);

        if (hackathon == null) throw new IllegalArgumentException("Hackathon non trovato");
        if(team== null) throw new IllegalArgumentException("Team non trovato");

        hackathon.registerTeam(team);
        hackathonRepository.save(hackathon);
        return "Team registrato all'Hackathon (id: "  + hackathon.getId() + ")";
    }

    private void validateTeamCreation(String teamName, User user) {
        if(user==null)throw new IllegalArgumentException("User non trovato.");
        if(user.isInTeam())throw new IllegalArgumentException("User già in un Team.");
        if(teamRepository.findById(teamName).isPresent())throw new IllegalArgumentException("Team name non disponible.");
    }

    private User getUser(String email) {
        User user = userRepository.findById(email).orElse(null);
        if(user==null)throw new IllegalArgumentException("User non trovato.");
        return user;
    }

}
