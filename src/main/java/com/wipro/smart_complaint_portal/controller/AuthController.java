package com.wipro.smart_complaint_portal.controller;

import com.wipro.smart_complaint_portal.dto.AuthResponseDto;
import com.wipro.smart_complaint_portal.dto.LoginRequestDto;
import com.wipro.smart_complaint_portal.dto.UserRegistrationDto;
import com.wipro.smart_complaint_portal.dto.UserResponseDto;
import com.wipro.smart_complaint_portal.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> registerUser(@Valid @RequestBody UserRegistrationDto registration){
        UserResponseDto response = userService.registerCustomer(registration);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto loginDto){
        AuthResponseDto response = userService.loginUser(loginDto);
        return ResponseEntity.ok(response);
    }
}
