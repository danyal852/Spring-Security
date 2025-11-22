package com.authservice.controller;

import com.authservice.dto.APIResponse;
import com.authservice.dto.LoginDto;
import com.authservice.dto.UserDto;
import com.authservice.entity.User;
import com.authservice.repository.UserRepository;
import com.authservice.service.AuthService;
import com.authservice.service.JWTService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private AuthService authService;
    private AuthenticationManager authenticationManager;
    private JWTService jwtService;
    private UserRepository userRepository;



    public AuthController(AuthService authService, AuthenticationManager authenticationManager, JWTService jwtService, UserRepository userRepository) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<APIResponse<String>> register(@RequestBody UserDto userDto){
        APIResponse<String> response = authService.register(userDto);
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
    }

    @PostMapping("/login")
    public ResponseEntity<APIResponse<String>> login(@RequestBody LoginDto loginDto){
        APIResponse<String> response = new APIResponse<>();
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword());

        try {
            Authentication authenticate = authenticationManager.authenticate(token);
            if (authenticate.isAuthenticated()) {
                String jwtToken = jwtService.genterateToken(loginDto.getUsername(), authenticate.getAuthorities().iterator().next().getAuthority());
                response.setMessage("success");
                response.setData(jwtToken);
                response.setStatus(200);
                return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
            }

        }catch(Exception e){
                e.printStackTrace();
            }
           response.setMessage("fail");
        response.setData("Invalid username or password");
        response.setStatus(401);
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
    }
    @GetMapping("/getuser")
    public User getUserByName(@RequestParam String username){
        return userRepository.findByUsername(username);
    }
}
