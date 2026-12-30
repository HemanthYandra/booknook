package com.hemanth.booknook.service.impl;

import com.hemanth.booknook.entity.User;
import com.hemanth.booknook.exception.ConflictException;
import com.hemanth.booknook.exception.UnauthorizedException;
import com.hemanth.booknook.model.LoginModel;
import com.hemanth.booknook.model.UserModel;
import com.hemanth.booknook.repository.UserRepository;
import com.hemanth.booknook.service.JwtService;
import com.hemanth.booknook.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public User register(UserModel model) {
        if (userRepository.findByEmail(model.getEmail()).isPresent()) {
            throw new ConflictException("Email already registered");
        }

        User user = new User();
        user.setName(model.getName());
        user.setEmail(model.getEmail());
        user.setPassword(passwordEncoder.encode(model.getPassword()));
        user.setRole("READER");
        return userRepository.save(user);
    }

    @Override
    public String login(LoginModel model) {
        User user = userRepository.findByEmail(model.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(model.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return jwtService.generateToken(user.getEmail(), user.getRole());
    }
}