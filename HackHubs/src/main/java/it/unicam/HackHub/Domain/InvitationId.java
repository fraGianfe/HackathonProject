package it.unicam.HackHub.Domain;

import java.util.Objects;

public record InvitationId(Team team, User receiver) {
    public InvitationId {
        Objects.requireNonNull(team, "team");
        Objects.requireNonNull(receiver, "receiver");
    }
}
