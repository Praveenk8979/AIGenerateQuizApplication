package com.quiz.controller;

import com.quiz.model.QuizResult;
import com.quiz.model.User;
import com.quiz.repo.QuizResultRepo;
import com.quiz.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

@Controller
public class ResultController {

    @Autowired
    QuizResultRepo resultRepo;

    @Autowired
    UserRepo userRepo;

    @GetMapping("/result-analysis")
    public String resultAnalysis(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);

        Page<QuizResult> resultPage;

        if (keyword != null && !keyword.isEmpty()) {
            resultPage = resultRepo.findByUser_NameContainingIgnoreCase(keyword, pageable);
        } else {
            resultPage = resultRepo.findAllByOrderByDateDesc(pageable);
        }

        model.addAttribute("results", resultPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", resultPage.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", size);
        return "result-analysis";
    }

    @GetMapping("/quiz-history")
    public String quizHistory(Model model,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "5") int size,
                              Principal principal){

        Pageable pageable = PageRequest.of(page, size);

        Page<QuizResult> historyPage;
        String userName = "Guest";

        if(principal != null){
            String email = principal.getName();
            User user = userRepo.findByEmail(email);

            if(user != null){
                userName = user.getName(); // ✅ UI ke liye
                historyPage = resultRepo.findByUser(user, pageable);
            } else {
                historyPage = resultRepo.findAllByOrderByDateDesc(pageable);
            }
        } else {
            historyPage = resultRepo.findAllByOrderByDateDesc(pageable);
        }

        model.addAttribute("history", historyPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", historyPage.getTotalPages());
        model.addAttribute("size", size);
        model.addAttribute("userName", userName); // ✅ IMPORTANT

        return "quiz-history";
    }
}
