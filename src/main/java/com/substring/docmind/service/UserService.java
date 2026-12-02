package com.substring.docmind.service;

import com.substring.docmind.dto.RegisterUserRequest;
import com.substring.docmind.dto.UserDto;
import com.substring.docmind.entity.Role;
import com.substring.docmind.entity.User;
import com.substring.docmind.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDto registerUser(@Valid RegisterUserRequest registerUserRequest) {

        //validation
        if(registerUserRequest.username().isBlank()){
            throw new IllegalArgumentException("Username cannot be blank");
        }
        if(userRepository.existsByUsername(registerUserRequest.username())){
            throw new IllegalArgumentException("Username already exists");
        }

        User user = new User();
        user.setUsername(registerUserRequest.username());
        user.setEmail(registerUserRequest.email());
        user.setPassword(passwordEncoder.encode(registerUserRequest.password()));
        user.setRole(Role.USER);
        User savedUser = userRepository.save(user);
        return new UserDto(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(), savedUser.getRole());
    }

    /**
     * Provisions an isolated, temporary guest account for instant limited-time access.
     */
    public User createGuestUser() {
        String shortId = UUID.randomUUID().toString().substring(0, 8);
        User guest = new User();
        guest.setUsername("guest_" + shortId);
        guest.setEmail("guest_" + shortId + "@lexivault.ai");
        guest.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        guest.setRole(Role.USER);
        return userRepository.save(guest);
    }
}
