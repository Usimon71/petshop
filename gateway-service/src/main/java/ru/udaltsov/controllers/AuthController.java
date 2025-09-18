package ru.udaltsov.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.udaltsov.dtos.AuthRequest;
import ru.udaltsov.dtos.AuthResponse;
import ru.udaltsov.dtos.UserDto;
import ru.udaltsov.services.LoginService;
import ru.udaltsov.services.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;
    private final LoginService loginService;

    @Autowired
    public AuthController(
            UserService userService,
            LoginService loginService) {
        this.userService = userService;
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(loginService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@RequestBody @Valid UserDto userDto) {
        var dto = userService.create(userDto);
        return ResponseEntity.ok(dto);
    }
}

