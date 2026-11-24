package it.unicam.HackHub.Domain;

public interface HackathonState {
    boolean registerTeam(Team team);

    boolean addSubmission(Team team, Submission submission);
}
