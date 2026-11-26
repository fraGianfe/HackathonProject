package it.unicam.hackhub.application.team;

import it.unicam.hackhub.application.team.ITeamHandler;
import it.unicam.hackhub.domain.hackathon.repository.HackathonRepository;
import it.unicam.hackhub.domain.team.repository.TeamRepository;
import it.unicam.hackhub.domain.user.repository.UserRepository;

import java.util.List;

public class TeamHandler implements ITeamHandler {


    private final TeamRepository teamRepository;
    private final HackathonRepository hackathonRepository;
    private final UserRepository userRepository;
    private final InvitationHandler InvitationHandler

    @Override
    public String createTeam(String userId, String teamName, List<String> invitedUsers) {
        return "";
    }

    @Override
    public String registerTeam(String teamName, Long hackathonId) {
        return "";
    }
}
