package com.example.library.api;

import com.example.library.api.dto.RegisterRequest;
import com.example.library.api.dto.UserResponse;
import com.example.library.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody RegisterRequest req) {
        return userService.register(req);
    }
}

