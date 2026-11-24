package it.unicam.hackhub.domain.user.repository;

import it.unicam.hackhub.domain.user.model.User;
import it.unicam.hackhub.domain.utils.Find;
import it.unicam.hackhub.domain.utils.Save;

import java.util.Optional;

public interface    UserRepository extends Save<User>, Find<User, String > {

    Optional<Object> findByEmail(String email);

}