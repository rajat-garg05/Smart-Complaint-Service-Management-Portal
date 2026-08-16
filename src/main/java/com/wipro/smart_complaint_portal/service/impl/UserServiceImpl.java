package com.wipro.smart_complaint_portal.service.impl;

import com.wipro.smart_complaint_portal.dto.AuthResponseDto;
import com.wipro.smart_complaint_portal.dto.LoginRequestDto;
import com.wipro.smart_complaint_portal.dto.UserRegistrationDto;
import com.wipro.smart_complaint_portal.dto.UserResponseDto;
import com.wipro.smart_complaint_portal.entity.Role;
import com.wipro.smart_complaint_portal.entity.User;
import com.wipro.smart_complaint_portal.exception.DuplicateResourceException;
import com.wipro.smart_complaint_portal.repository.RoleRepository;
import com.wipro.smart_complaint_portal.repository.UserRepository;
import com.wipro.smart_complaint_portal.security.JwtUtil;
import com.wipro.smart_complaint_portal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public UserResponseDto registerCustomer(UserRegistrationDto dto) {

        if(userRepository.existsByEmail(dto.getEmail())){
            throw new DuplicateResourceException("Email is already registered.");
        }

        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseThrow(() -> new RuntimeException("Error: Role CUSTOMER not found."));

        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(customerRole);

        User savedUser = userRepository.save(user);

        UserResponseDto response = new UserResponseDto();
        response.setId(savedUser.getId());
        response.setFirstName(savedUser.getFirstName());
        response.setLastName(savedUser.getLastName());
        response.setEmail(savedUser.getEmail());
        response.setRoleName(savedUser.getRole().getName());

        return response;
    }

    @Override
    public AuthResponseDto loginUser(LoginRequestDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.getEmail(),
                        loginDto.getPassword()
                )
        );

        User user = userRepository.findByEmail(loginDto.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().getName());

        return new AuthResponseDto(token, user.getEmail(), user.getRole().getName());
    }
}
