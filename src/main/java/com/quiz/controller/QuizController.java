package com.quiz.controller;

import com.quiz.model.Question;
import com.quiz.service.GeminiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class QuizController {

    @Autowired
    GeminiService geminiService;

    @GetMapping("/startTest")
    public String startTest(){
        return "prompt";
    }

    @GetMapping("/generateQuiz")
    public String generateQuiz(@RequestParam String prompt,
                               Model model,
                               HttpSession session){

        int count = extractNumber(prompt);

        List<Question> questions = geminiService.generateQuestions(prompt, count);

        if(questions == null || questions.isEmpty()){
            questions = getDummyQuestions(count);
        }

        session.setAttribute("questions", questions);

        model.addAttribute("questions", questions);

        return "quiz";
    }

    // ✅ Extract number from prompt (e.g. "5 questions java")
    private int extractNumber(String prompt){
        try{
            String num = prompt.replaceAll("\\D", "");
            if(!num.isEmpty()){
                return Integer.parseInt(num);
            }
        }catch(Exception e){}
        return 10; // default
    }

    // ✅ Dynamic dummy
    private List<Question> getDummyQuestions(int count){
        List<Question> list = new ArrayList<>();

        for(int i=1; i<=count; i++){
            Question q = new Question();
            q.setQuestion("Question " + i);
            q.setOptions(new ArrayList<>(List.of("A","B","C","D")));
            q.setAnswer("A");
            list.add(q);
        }
        return list;
    }
}