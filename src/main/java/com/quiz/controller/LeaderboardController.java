package com.quiz.controller;

import com.quiz.model.User;
import com.quiz.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class LeaderboardController {

    @Autowired
    UserRepo userRepo;

    @GetMapping("/leaderboard")
    public String showLeaderboard(Model model) {

        List<User> users = userRepo.findAllByOrderByScoreDesc();
        model.addAttribute("users", users);

        // Top scorer (1st rank)
        User topUser = users.isEmpty() ? null : users.get(0);


        model.addAttribute("topUser", topUser);

        return "leaderboard";
    }

}
