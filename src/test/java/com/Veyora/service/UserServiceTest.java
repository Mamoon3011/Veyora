package com.Veyora.service;

import com.Veyora.auth.JwtService;
import com.Veyora.dto.RegisterRequest;
import com.Veyora.entity.User;
import com.Veyora.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;

    @InjectMocks private UserService userService;

    @Test
    void registrationNormalizesEmailHashesPasswordAndAlwaysAssignsCustomerRole() {
        RegisterRequest request = new RegisterRequest(
                "New Customer", " Customer@Example.com ", "Password123!");
        when(userRepository.existsByEmail("customer@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.register(request);

        assertEquals("customer@example.com", saved.getEmail());
        assertEquals("bcrypt-hash", saved.getPassword());
        assertEquals("CUSTOMER", saved.getRole());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("CUSTOMER", captor.getValue().getRole());
    }
}
