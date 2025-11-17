package com.authservice.service;

import com.authservice.dto.APIResponse;
import com.authservice.dto.UserDto;
import com.authservice.entity.User;
import com.authservice.repository.UserRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public APIResponse<String> register(UserDto dto) {
        APIResponse<String> response = new APIResponse<>();
        if(userRepository.existsByUsername(dto.getUsername())) {
            response.setMessage("Error,Username is already taken!");
            response.setStatus(500);
            response.setData("username exists");
            return response;
        }
        if(userRepository.existsByEmail(dto.getEmail())) {
            response.setMessage("Error,Email is already taken!");
            response.setStatus(500);
            response.setData("email exists");
            return response;
        }
        User user = new User();
        BeanUtils.copyProperties(dto,user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userRepository.save(user);
        response.setMessage("Register successfully!");
        response.setStatus(200);
        response.setData("Done");
        return response;
    }


}
