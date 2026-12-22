package com.ecommerce.customer_service.controller;

import com.ecommerce.customer_service.dto.Credentials;
import com.ecommerce.customer_service.service.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@SecurityRequirements
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    public record Registration(Long customerId) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Registration register(@Valid @RequestBody Credentials request) {
        return new Registration(auth.register(request));
    }

    @PostMapping("/login")
    public AuthService.Token login(@Valid @RequestBody Credentials request) {
        return auth.login(request);
    }
}
