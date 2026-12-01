package it.unicam.hackhub.domain.invitation.repository;

import it.unicam.hackhub.domain.invitation.model.Invitation;
import it.unicam.hackhub.domain.invitation.model.InvitationId;
import it.unicam.hackhub.domain.utils.Find;
import it.unicam.hackhub.domain.utils.Save;

import java.util.List;

public interface InvitationRepository extends
        Save<Invitation>,
        Find<Invitation, InvitationId>,
        Delete
{
    boolean existsById(InvitationId id);
    List<Invitation> findAll(String userId);
}