package com.ecommerce.customer_service.service;

import com.ecommerce.customer_service.dto.Credentials;
import com.ecommerce.customer_service.entity.Customer;
import com.ecommerce.customer_service.repository.CustomerRepository;
import java.nio.charset.StandardCharsets;
import java.time.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class AuthService {
    private final CustomerRepository customers;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final Duration lifetime;

    public AuthService(CustomerRepository customers, PasswordEncoder passwords, JwtEncoder encoder,
                       @Value("${jwt.lifetime}") Duration lifetime) {
        this.customers = customers;
        this.passwords = passwords;
        this.encoder = encoder;
        this.lifetime = lifetime;
    }

    @Transactional
    public Long register(Credentials request) {
        checkLength(request);
        return customers.save(new Customer(request.email(), passwords.encode(request.password()))).getId();
    }

    public record Token(String accessToken, Instant expiresAt) {}

    public Token login(Credentials request) {
        checkLength(request);
        var customer = customers.findByEmail(request.email())
                .filter(c -> passwords.matches(request.password(), c.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Invalid credentials"));
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer("customer-service").subject(customer.getId().toString())
                .issuedAt(now).expiresAt(now.plus(lifetime)).claim("scope", customer.getRole().name()).build();
        return new Token(encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue(), claims.getExpiresAt());
    }

    private void checkLength(Credentials request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(BAD_REQUEST, "Password exceeds 72 UTF-8 bytes");
        }
    }
}
