package it.unicam.HackHub.Domain;

import java.util.Objects;

public class InProgressState implements HackathonState {
    private final Hackathon hackathon;

    public InProgressState(Hackathon hackathon) {
        this.hackathon = Objects.requireNonNull(hackathon, "hackathon");
    }

    @Override
    public boolean registerTeam(Team team) {
        return false;
    }

    @Override
    public boolean addSubmission(Team team, Submission submission) {
        return hackathon.addSubmission(team, submission);
    }
}
