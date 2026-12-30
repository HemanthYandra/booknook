package com.hemanth.booknook.service;

import com.hemanth.booknook.entity.User;
import com.hemanth.booknook.model.LoginModel;
import com.hemanth.booknook.model.UserModel;

public interface UserService {
    User register(UserModel model);

    String login(LoginModel model);
}