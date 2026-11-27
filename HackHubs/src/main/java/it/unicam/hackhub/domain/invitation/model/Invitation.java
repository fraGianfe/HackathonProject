package it.unicam.hackhub.domain.invitation.model;

import java.time.LocalDate;
import java.util.Objects;

public class Invitation {
    public enum Status {
        PENDING, ACCEPTED, DENIED, DELETED
    }

    private final InvitationId id;
    private final LocalDate date;
    private Status status = Status.PENDING;

    public Invitation(InvitationId id, LocalDate date) {
        this.id = Objects.requireNonNull(id, "id");
        this.date = Objects.requireNonNull(date, "date");
    }

    public InvitationId getInvitationId() { return id; }
    public LocalDate getDate() { return date; }
    public synchronized Status getStatus() { return status; }

    public synchronized void accept() {
        requirePending();
        if (!id.team().addMember(id.receiver())) {
            throw new IllegalStateException("Receiver cannot join the invited team");
        }
        status = Status.ACCEPTED;
    }

    public synchronized void denied() {
        requirePending();
        status = Status.DENIED;
    }

    public synchronized void delete() {
        requirePending();
        status = Status.DELETED;
    }

    private void requirePending() {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Invitation has already been resolved: " + status);
        }
    }

    @Override
    public final boolean equals(Object other) {
        return this == other || (other instanceof Invitation invitation && id.equals(invitation.id));
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
