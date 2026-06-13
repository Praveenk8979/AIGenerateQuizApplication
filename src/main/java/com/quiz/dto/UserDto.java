package com.quiz.dto;

import lombok.Data;

@Data
public class UserDto {

    private String name;
    private String email;
    private String password;
    private int score;

}
