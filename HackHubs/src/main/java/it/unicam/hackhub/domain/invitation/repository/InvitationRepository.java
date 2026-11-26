package it.unicam.hackhub.domain.invitation.repository;

import it.unicam.hackhub.domain.invitation.model.Invitation;
import it.unicam.hackhub.domain.utils.Find;
import it.unicam.hackhub.domain.utils.Save;

public interface InvitationRepository extends Save<Invitation>, Find<Invitation, InvitationId> {

}