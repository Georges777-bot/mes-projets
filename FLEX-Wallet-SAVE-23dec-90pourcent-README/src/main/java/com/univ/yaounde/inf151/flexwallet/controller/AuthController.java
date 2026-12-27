package com.univ.yaounde.inf151.flexwallet.controller;

import com.univ.yaounde.inf151.flexwallet.entity.User;
import com.univ.yaounde.inf151.flexwallet.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public User register(@RequestBody Map<String, String> body) {
        return userService.registerUser(body.get("fullName"), body.get("emailOrUsername"), body.get("pin"));
    }

    @PostMapping("/{id}/freeze")
    public User freeze(@PathVariable Long id) {
        return userService.freezeUser(id);
    }

    @PostMapping("/{id}/unfreeze")
    public User unfreeze(@PathVariable Long id) {
        return userService.unfreezeUser(id);
    }

    @PostMapping("/login")
    public User login(@RequestBody Map<String, String> body) {
        return userService.login(body.get("emailOrUsername"), body.get("pin"));
    }
}