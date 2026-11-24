package it.unicam.hackhub.domain.team.repository;

import it.unicam.hackhub.domain.team.model.Team;
import it.unicam.hackhub.domain.utils.Find;
import it.unicam.hackhub.domain.utils.Save;

public interface TeamRepository extends Save<Team>, Find<Team, String> {

}