package com.univ.yaounde.inf151.flexwallet.repository;

import com.univ.yaounde.inf151.flexwallet.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailOrUsername(String emailOrUsername);
}