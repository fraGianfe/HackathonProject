package it.unicam.HackHub.Domain;

import java.util.Optional;

public interface    UserRepository extends  Save<User>, Find<User, String > {

    Optional<Object> findByEmail(String email);

}