package it.unicam.hackhub.domain.staff.repository;

import it.unicam.hackhub.domain.staff.model.StaffMember;
import it.unicam.hackhub.domain.utils.Find;
import it.unicam.hackhub.domain.utils.Save;

public interface StaffMemberRepository extends Save<StaffMember>, Find<StaffMember, String> {

}