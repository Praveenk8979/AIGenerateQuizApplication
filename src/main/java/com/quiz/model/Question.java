package com.quiz.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class Question  implements Serializable {

    private String question;

    private List<String> options;

    private String answer;


}
