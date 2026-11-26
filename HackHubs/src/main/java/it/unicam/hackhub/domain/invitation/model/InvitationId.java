package it.unicam.hackhub.domain.invitation.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.user.model.User;

import java.io.Serializable;
import java.util.Objects;

public class InvitationId implements Serializable {
    private Team team;
    private User invitee;


    public void accept() {
        if (invitee.isInTeam()) {
            throw new RuntimeException("ERROR, user already has a team");
        }
        this.team.addMember(invitee);
        this.invitee.setTeam(team);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof InvitationId that &&
                Objects.equals(team, that.team) &&
                Objects.equals(invitee, that.invitee);

    }

    @Override
    public int hashCode() {
        return Objects.hash(team, invitee);
    }
}