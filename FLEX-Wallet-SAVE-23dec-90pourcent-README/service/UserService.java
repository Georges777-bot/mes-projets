package com.univ.yaounde.inf151.flexwallet.service;

import com.univ.yaounde.inf151.flexwallet.entity.User;
import com.univ.yaounde.inf151.flexwallet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(String fullName, String emailOrUsername, String pin) {
        if (userRepository.findByEmailOrUsername(emailOrUsername).isPresent()) {
            throw new IllegalArgumentException("L'email ou le nom d'utilisateur existe déjà");
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmailOrUsername(emailOrUsername);
        user.setPasswordHashOrDemoPin(pin);
        user.setStatus(User.Status.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    public User login(String emailOrUsername, String pin) {
        Optional<User> optionalUser = userRepository.findByEmailOrUsername(emailOrUsername);
        
        if (!optionalUser.isPresent()) {
            throw new IllegalArgumentException("Identifiants invalides");
        }

        User user = optionalUser.get();
        if (!user.getPasswordHashOrDemoPin().equals(pin)) {
            throw new IllegalArgumentException("Identifiants invalides");
        }

        return user;
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
    }
}