package com.quiz.service;


import com.quiz.dto.UserDto;
import com.quiz.model.User;

public interface UserService {

    void saveUser(UserDto dto);

    boolean isEmailAlreadyRegistered(String email);

   // void updateScore(int userId, int marks);
    void addScore(User user, int marks);
}
