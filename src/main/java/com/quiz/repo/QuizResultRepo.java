package com.quiz.repo;

import com.quiz.model.QuizResult;
import com.quiz.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizResultRepo extends JpaRepository<QuizResult,Long> {

    List<QuizResult> findByUser(User user);

    List<QuizResult> findTop5ByOrderByPercentageDesc();

    Page<QuizResult> findByUser_NameContainingIgnoreCase(String name, Pageable pageable);


    Page<QuizResult> findAllByOrderByDateDesc(Pageable pageable);

    Page<QuizResult> findByUser(User user, Pageable pageable);
}

