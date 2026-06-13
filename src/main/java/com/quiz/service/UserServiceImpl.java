package com.quiz.service;

import com.quiz.dto.UserDto;
import com.quiz.model.User;
import com.quiz.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService{

    @Autowired
    UserRepo userRepo;

    @Autowired
    BCryptPasswordEncoder encoder;


    @Override
    public void saveUser(UserDto dto) {

        User user=new User();

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        String hashedPassword=encoder.encode(dto.getPassword());
        user.setPassword(hashedPassword);

        user.setRole("USER");

        userRepo.save(user);

    }

    @Override
    public boolean isEmailAlreadyRegistered(String email) {
        return userRepo.findByEmail(email) != null;
    }

//    @Override
//    public void updateScore(int userId, int marks) {
//        User user=userRepo.findById(userId).orElseThrow(()->
//                new RuntimeException("User not found.."));
//
//        user.setScore(user.getScore()+marks);
//        userRepo.save(user);
//
//
//    }
    @Override
    public void addScore(User user, int marks){
        user.setScore(user.getScore()+marks);
        userRepo.save(user);
    }
}
