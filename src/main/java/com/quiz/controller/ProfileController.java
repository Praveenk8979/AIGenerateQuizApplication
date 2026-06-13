package com.quiz.controller;

import com.quiz.file.FileStorageProperties;
import com.quiz.model.User;
import com.quiz.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;

@Controller
public class ProfileController {

    @Autowired
    UserRepo userRepo;

    @Autowired
    PasswordEncoder encoder;

    @GetMapping("/profile")
    public String profile(Model model, Principal principal){
        if(principal == null){
            return "redirect:/login";
        }

        String email=principal.getName();
        User user = userRepo.findByEmail(email);

        model.addAttribute("user",user);

        return "profile";

    }

        @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Principal principal,
                                 Model model){

        if(principal == null){
            return "redirect:/login";
        }

        String email = principal.getName();
        User user = userRepo.findByEmail(email);

        if(user == null){
            model.addAttribute("error", "User not found");
            return "profile";
        }

        // 🔍 DEBUG (temporary check)
        System.out.println("OLD INPUT: " + oldPassword);
        System.out.println("DB PASS: " + user.getPassword());

        // ✅ OLD PASSWORD CHECK
        if(!encoder.matches(oldPassword, user.getPassword())){
            model.addAttribute("error", "❌ Current password is incorrect");
            model.addAttribute("user", user);
            return "profile";
        }

        // ✅ NEW PASSWORD MATCH
        if(!newPassword.equals(confirmPassword)){
            model.addAttribute("error", "❌ New passwords do not match");
            model.addAttribute("user", user);
            return "profile";
        }

        // ✅ UPDATE PASSWORD
        user.setPassword(encoder.encode(newPassword));
        userRepo.save(user);

        model.addAttribute("success", "✅ Password updated successfully");
        model.addAttribute("user", user);

        return "profile";
    }
    }
