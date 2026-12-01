package it.unicam.hackhub.application.invitation;

import it.unicam.hackhub.application.dto.response.InvitationResponse;
import it.unicam.hackhub.domain.hackathon.repository.HackathonRepository;
import it.unicam.hackhub.domain.invitation.model.Invitation;
import it.unicam.hackhub.domain.invitation.model.InvitationId;
import it.unicam.hackhub.domain.invitation.repository.InvitationRepository;
import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.team.repository.TeamRepository;
import it.unicam.hackhub.domain.user.model.User;
import it.unicam.hackhub.domain.user.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class InvitationHandler implements IInvitationHandler {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final InvitationRepository invitationRepository;
    private final HackathonRepository hackathonRepository;

    @Override
    public String inviteUser(String userId, String teamMember) {

      if (!validateEmail(userId)){ throw new IllegalArgumentException("Invalid email"); }

      User user= getUser(userId);
      User teamUser = getUser(teamMember);
      Team team = teamUser.getTeam();

        if(invitationRepository.existsById(new InvitationId(team, user))) {
            throw new IllegalArgumentException("Invitation already exists");
        }

        Invitation invitation = new Invitation(LocalDate.now(), team, user);

        invitationRepository.save(invitation);

        return "Invitation saved";
    }

    @Override
    public String acceptInvitation(String userId, String teamName) {
        User user = getUser(userEmail);
        Team team = getTeam(teamName);
        InvitationId invitationId = new InvitationId(team, user);

        Invitation invitation = findInvitation(invitationId);

        if(hackathonRepository.inActiveHackathon(invitation.getId().getTeam())) {
            throw new IllegalArgumentException("Can't accept, team in a active hackathon");
        }

        invitation.accept();

        invitationRepository.delete(invitation);

        return "Invito accettato!";
    }

    @Override
    public String declineInvitation(String userId, String teamName) {
        User user = getUser(userEmail);
        Team team = getTeam(teamName);
        InvitationId invitationId = new InvitationId(team, user);

        Invitation invitation = findInvitation(invitationId);

        invitationRepository.delete(invitation);

        return "Invitation deleted";
    }

    @Override
    public List<InvitationResponse> getInvitations(String userId) {

        return invitationRepository.findAll(userId).stream()
                .map(i -> new InvitationResponse(
                        i.getDate(),
                        i.getId().getTeam().getName(),
                        i.getId().getReceiver().getEmail())
                ).collect(Collectors.toList());
    }

    @Override
    public void createInvitations(Team team, List<String> invitedUsers) {
        if(invitedUsers == null || invitedUsers.isEmpty()) return;

        List<User> users = userRepository.findAllById(invitedUsers);

        List<Invitation> invitations = users.stream()
                .map(user -> new Invitation(LocalDate.now(), team, user))
                .collect(Collectors.toList());

        invitationRepository.saveAll(invitations);

    }

    private boolean validateEmail(String email) {
        Pattern pattern = Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@"+"(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");
        if(email == null || email.isEmpty()) return false;

        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    private Invitation findInvitation(InvitationId invitationId) {
        Invitation invitation = invitationRepository.findById(invitationId).orElse(null);

        if(invitation == null) {
            throw new IllegalArgumentException("Invito non trovato");
        }

        return invitation;
    }

    private User getUser(String email) {
        User user = userRepository.findById(email).orElse(null);

        if(user == null) {
            throw new IllegalArgumentException("User non trovato");
        }

        return user;
    }

    private Team getTeam(String teamName) {
        Team team = teamRepository.findById(teamName).orElse(null);
        if(team == null) {
            throw new IllegalArgumentException("Team non trovato");
        }

        return team;
    }


}
