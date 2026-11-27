package it.unicam.hackhub.domain.invitation.model;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.user.model.User;

import java.util.Objects;

public record InvitationId(Team team, User receiver) {
    public InvitationId {
        Objects.requireNonNull(team, "team");
        Objects.requireNonNull(receiver, "receiver");
    }
}
