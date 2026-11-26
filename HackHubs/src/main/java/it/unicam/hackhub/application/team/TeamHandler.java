package it.unicam.hackhub.application.team;

import java.util.List;

public interface TeamHandler {

String createTeam(String userId, String teamName, List<String> invitedUsers);

String registerTeam(String teamName, Long hackathonId);

}
