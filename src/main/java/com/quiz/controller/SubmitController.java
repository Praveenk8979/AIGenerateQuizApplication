package com.quiz.controller;

import com.quiz.model.Question;
import com.quiz.model.QuizResult;
import com.quiz.model.User;
import com.quiz.repo.QuizResultRepo;
import com.quiz.repo.UserRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
public class SubmitController {

    @Autowired
    QuizResultRepo resultRepo;

    @Autowired
    UserRepo userRepo;

    @PostMapping("/submitQuiz")
    public String submitQuiz(@RequestParam Map<String,String> answers,
                             Model model,
                             HttpSession session,
                             Principal principal){

        List<Question> questions = (List<Question>) session.getAttribute("questions");

        if(questions == null){
            return "redirect:/startTest";
        }

        int total = questions.size();
        int correct = 0;
        int attempted = 0;

        for(int i=0;i<questions.size();i++){

            String key = "q"+i;

            if(answers.containsKey(key)){
                attempted++;

                String userAns = answers.get(key);
                String correctAns = questions.get(i).getAnswer();

                // ✅ FIXED COMPARISON
                if(userAns != null && correctAns != null &&
                        userAns.trim().equalsIgnoreCase(correctAns.trim())){
                    correct++;
                }

//                if(userAns.equals(correctAns)){
//                    correct++;
//
//                }
            }
        }

        int wrong = attempted - correct;
        double percentage = (correct * 100.0)/total;

        QuizResult result = new QuizResult();

        User user=null;

        if(principal !=null){
            user=userRepo.findByEmail(principal.getName());
            result.setUser(user);
        }
//        if (principal != null) {
//            String email = principal.getName();
//            User user = userRepo.findByEmail(email);
//
//            if (user != null) {
//                result.setUser(user);
//            } else {
//                System.out.println("User not found for email: " + email);
//            }
//        } else {
//            System.out.println("Principal is null");
//        }
        result.setTotal(total);
        result.setCorrect(correct);
        result.setWrong(wrong);
        result.setAttempted(attempted);
        result.setPercentage(percentage);
        result.setDate(LocalDateTime.now());

        resultRepo.save(result);

        if (user != null) {
            if(correct > user.getScore()){
                user.setScore(correct); // only update if better
                userRepo.save(user);
            }
        }

        model.addAttribute("result", result);

        return "result";
    }
}
