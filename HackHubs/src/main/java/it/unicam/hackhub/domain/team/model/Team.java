package it.unicam.hackhub.domain.team.model;

import it.unicam.hackhub.domain.user.model.User;
import lombok.Getter;

import java.util.Set;

public class Team {

@Getter
private String name;

private Set<User> members;

    public void addMember(User user) {
        this.members.add(user);
    }





}
