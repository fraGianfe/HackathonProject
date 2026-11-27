package it.unicam.hackhub.domain.hackathon.repository;

import it.unicam.hackhub.domain.hackathon.model.Hackathon;
import it.unicam.hackhub.domain.utils.Find;
import it.unicam.hackhub.domain.utils.Save;

public interface HackathonRepository extends Save<Hackathon>, Find<Hackathon,Long> {

}