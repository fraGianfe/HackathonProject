package it.unicam.hackhub.domain.hackathon.model;

import it.unicam.hackhub.domain.submission.model.Submission;
import it.unicam.hackhub.domain.team.model.Team;

import java.util.Objects;

public class SubscriptionState implements HackathonState {
    private final Hackathon hackathon;

    public SubscriptionState(Hackathon hackathon) {
        this.hackathon = Objects.requireNonNull(hackathon, "hackathon");
    }

    @Override
    public boolean registerTeam(Team team) {
        return hackathon.addTeam(team);
    }

    @Override
    public boolean addSubmission(Team team, Submission submission) {
        return false;
    }
}
