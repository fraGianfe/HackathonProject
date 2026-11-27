package it.unicam.hackhub.domain.hackathon.model;

import it.unicam.hackhub.domain.submission.model.Submission;
import it.unicam.hackhub.domain.team.model.Team;

public interface HackathonState {
    boolean registerTeam(Team team);

    boolean addSubmission(Team team, Submission submission);
}
