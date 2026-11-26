package it.unicam.hackhub.domain.invitation.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.user.model.User;

public class Invitation {
    private User user;
    private Team team;



    private Invitation(User user, Team team) {
        this.user = user;
    }


}
