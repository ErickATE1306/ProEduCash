package com.educash.controller;

import com.educash.model.UserAccount;
import com.educash.service.UserService;
import org.springframework.web.bind.annotation.*;   // <- importante
// NO uses io.swagger.v3.oas.annotations.parameters.RequestBody aquí
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000") // <--- permite solicitudes desde React
public class AuthController {



    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    public record RegisterRequest(String username, String email, String password) {}
    public record LoginRequest(String username, String password) {}
    public record AuthResponse(Long id, String username, String email) {}

    @PostMapping("/register")
    public AuthResponse register(@org.springframework.web.bind.annotation.RequestBody RegisterRequest request) {
        UserAccount user = userService.register(
                request.username(),
                request.email(),
                request.password()
        );
        return new AuthResponse(user.getId(), user.getUsername(), user.getEmail());
    }

    @PostMapping("/login")
    public AuthResponse login(@org.springframework.web.bind.annotation.RequestBody LoginRequest request) {
        UserAccount user = userService.login(
            request.username(),
            request.password()
        );
        return new AuthResponse(user.getId(), user.getUsername(), user.getEmail());
    }
}
