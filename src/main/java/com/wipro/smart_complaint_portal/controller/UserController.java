package com.wipro.smart_complaint_portal.controller;

import com.wipro.smart_complaint_portal.dto.UserResponseDto;
import com.wipro.smart_complaint_portal.entity.User;
import com.wipro.smart_complaint_portal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/engineers")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponseDto> getEngineers() {
        return userRepository.findByRole_Name("ENGINEER").stream()
                .map(user -> {
                    UserResponseDto dto = new UserResponseDto();
                    dto.setId(user.getId());
                    dto.setFirstName(user.getFirstName());
                    dto.setLastName(user.getLastName());
                    dto.setEmail(user.getEmail());
                    dto.setRoleName(user.getRole().getName());
                    return dto;
                })
                .collect(Collectors.toList());
    }
}
