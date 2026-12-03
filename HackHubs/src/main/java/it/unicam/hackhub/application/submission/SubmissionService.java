package it.unicam.hackhub.application.submission;

import it.unicam.hackhub.domain.submission.model.Submission;
import it.unicam.hackhub.domain.user.model.User;
import it.unicam.hackhub.domain.user.repository.UserRepository;
import it.unicam.hackhub.application.dto.SubmissionCommand;
import it.unicam.hackhub.domain.hackathon.model.Hackathon;
import it.unicam.hackhub.domain.hackathon.repository.HackathonRepository;
import it.unicam.hackhub.domain.team.model.Team;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SubmissionService implements ISubmissionService {
    private final HackathonRepository hackathonRep;
    private final UserRepository userRep;

    public SubmissionService(HackathonRepository hackathonRep, UserRepository userRep) {
        this.hackathonRep = hackathonRep;
        this.userRep = userRep;
    }

    @Override
    public String sendSubmission(SubmissionCommand sendCommand) {
        Hackathon hackathon= getHackathon(sendCommand.hackathonId());
        Team team = getUser(sendCommand.userEmail()).getTeam();
        hackathon.addSubmission(Team team, new Submission(sendCommand.url()));
        hackathonRep.save(hackathon);
        return "Submission sent";
    }

    private User getUser(String email ){
       return userRep.findById(email).orElseThrow(()->throw new IllegalArgumentException("User not found"));
    }

    private Hackathon getHackathon(Long id){
        return hackathonRep.findById(id).orElseThrow(()->new  IllegalArgumentException("Hackathon Not Found"));
    }
}
