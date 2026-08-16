package com.wipro.smart_complaint_portal.service.impl;

import com.wipro.smart_complaint_portal.dto.ComplaintRequestDto;
import com.wipro.smart_complaint_portal.dto.ComplaintResponseDto;
import com.wipro.smart_complaint_portal.entity.Complaint;
import com.wipro.smart_complaint_portal.entity.User;
import com.wipro.smart_complaint_portal.enums.ComplaintStatus;
import com.wipro.smart_complaint_portal.enums.Priority;
import com.wipro.smart_complaint_portal.repository.ComplaintRepository;
import com.wipro.smart_complaint_portal.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceImplTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ComplaintServiceImpl complaintService;

    private User mockUser;
    private ComplaintRequestDto requestDto;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("customer@wipro.com");
        mockUser.setFirstName("John");
        mockUser.setLastName("Doe");

        requestDto = new ComplaintRequestDto();
        requestDto.setTitle("Internet Down");
        requestDto.setDescription("My router is blinking red.");
        requestDto.setPriority(Priority.HIGH);

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("customer@wipro.com");
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testCreateComplaint_Success() {
        when(userRepository.findByEmail("customer@wipro.com")).thenReturn(Optional.of(mockUser));

        Complaint savedComplaint = new Complaint();
        savedComplaint.setId(100L);
        savedComplaint.setTitle(requestDto.getTitle());
        savedComplaint.setDescription(requestDto.getDescription());
        savedComplaint.setPriority(requestDto.getPriority());
        savedComplaint.setStatus(ComplaintStatus.OPEN);
        savedComplaint.setCustomer(mockUser);

        when(complaintRepository.save(any(Complaint.class))).thenReturn(savedComplaint);

        ComplaintResponseDto response = complaintService.createComplaint(requestDto);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("Internet Down", response.getTitle());
        assertEquals("OPEN", response.getStatus());
        assertEquals("customer@wipro.com", response.getCustomerEmail());

        verify(complaintRepository, times(1)).save(any(Complaint.class));
    }
}
