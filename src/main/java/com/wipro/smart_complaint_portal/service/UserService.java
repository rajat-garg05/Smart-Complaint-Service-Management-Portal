package com.wipro.smart_complaint_portal.service;

import com.wipro.smart_complaint_portal.dto.AuthResponseDto;
import com.wipro.smart_complaint_portal.dto.LoginRequestDto;
import com.wipro.smart_complaint_portal.dto.UserRegistrationDto;
import com.wipro.smart_complaint_portal.dto.UserResponseDto;

public interface UserService {
    UserResponseDto registerCustomer(UserRegistrationDto dto);
    AuthResponseDto loginUser(LoginRequestDto loginDto);
}
