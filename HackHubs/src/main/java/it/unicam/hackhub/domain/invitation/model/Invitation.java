package it.unicam.hackhub.domain.invitation.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.user.model.User;

import java.time.LocalDate;

public class Invitation {

private InvitationId id;
private LocalDate  date;



    public Invitation(LocalDate date, Team team, User invitee) {
        this.date = date;
        this.id = new InvitationId(team, invitee);

    }
publiic void accept(){
        this.getId().accept();
    }

}
