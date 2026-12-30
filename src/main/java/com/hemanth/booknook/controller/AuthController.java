package com.hemanth.booknook.controller;

import com.hemanth.booknook.entity.User;
import com.hemanth.booknook.model.LoginModel;
import com.hemanth.booknook.model.UserModel;
import com.hemanth.booknook.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public User register(@Valid @RequestBody UserModel model) {
        return userService.register(model);
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginModel model) {
        String token = userService.login(model);
        return Map.of("token", token);
    }
}