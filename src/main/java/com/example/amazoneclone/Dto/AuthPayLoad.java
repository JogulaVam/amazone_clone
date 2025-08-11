package com.example.amazoneclone.Dto;

import com.example.amazoneclone.model.User;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthPayLoad {
    private String accessToken;
    private User user;
}