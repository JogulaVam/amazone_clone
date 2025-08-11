package com.example.amazoneclone.controller;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import com.example.amazoneclone.Dto.AuthPayLoad;
import com.example.amazoneclone.Dto.LoginInput;
import com.example.amazoneclone.Dto.RegisterInput;
import com.example.amazoneclone.model.User;
import com.example.amazoneclone.repository.UserRepository;
import com.example.amazoneclone.security.JwtUtils;
import com.example.amazoneclone.services.AuthService;

@Controller
public class AuthGraphQLController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    public AuthGraphQLController(AuthService authService,
                                 AuthenticationManager authenticationManager,
                                 JwtUtils jwtUtils,
                                 UserRepository userRepository) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
    }

    @MutationMapping
    public AuthPayLoad register(@Argument RegisterInput input) {
        User saved = authService.registerCustomer(input);

        // authenticate to produce JWT
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(input.getUsername(), input.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtils.generateToken(authentication);

        return new AuthPayLoad(token, saved);
    }

    @MutationMapping
    public AuthPayLoad login(@Argument LoginInput input) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(input.getUsername(), input.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtils.generateToken(authentication);
        User u = userRepository.findByUsername(input.getUsername()).orElseThrow();
        return new AuthPayLoad(token, u);
    }
    
    @QueryMapping
    public String hello() {
        return "GraphQL is alive!";
    }
    
//    @MutationMapping
//    @PreAuthorize("hasRole('ADMIN')")
//    public Product addProduct(@Argument ProductInput input) { ... }

}

