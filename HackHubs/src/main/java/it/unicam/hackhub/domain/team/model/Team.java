package it.unicam.hackhub.domain.team.model;

import it.unicam.hackhub.domain.user.model.User;

import java.util.Set;

public class Team {

private String name;

private Set<User> members;

    public String getName() {
        return name;
    }

    public void addMember(User user) {
        this.members.add(user);
    }





}
