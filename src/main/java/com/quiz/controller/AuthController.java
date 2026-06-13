package com.quiz.controller;

import com.quiz.dto.UserDto;
import com.quiz.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    UserService userService;

    @GetMapping("/")
    public String home(){
        return "redirect:/login";
    }

    @GetMapping("/login")
    public  String login(){
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model){
        model.addAttribute("userDto", new UserDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("userDto") UserDto userDto, Model model){

        if(userService.isEmailAlreadyRegistered(userDto.getEmail())){
            model.addAttribute("error", "Email Already exist!..");
            return "register";
        }

        userService.saveUser(userDto);

        return "redirect:/login?success";
    }

    @GetMapping("/dashboard")
    public String dashboard(){
        return "dashboard";
    }
}
