package com.ecommerce.web_common.config;

import com.ecommerce.web_common.exception.ApiErrors;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Import(ApiErrors.class)
public class ApiConfig {
    @Bean
    SecurityFilterChain api(HttpSecurity http, @Value("${checkout.secret:}") String secret) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/register", "/auth/login", "/swagger-ui/**",
                                "/swagger-ui.html", "/v3/api-docs/**", "/error").permitAll()
                        .requestMatchers("/internal/**").access((user, context) ->
                                new AuthorizationDecision(matches(secret, context.getRequest().getHeader("X-Checkout-Key"))))
                        .requestMatchers(HttpMethod.GET, "/products/**").permitAll()
                        .requestMatchers("/products/**", "/categories/**", "/inventory/**").hasAuthority("SCOPE_ADMIN")
                        .requestMatchers("/cart/**", "/orders/**").hasAnyAuthority("SCOPE_CUSTOMER", "SCOPE_ADMIN")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
                .build();
    }

    private boolean matches(String secret, String supplied) {
        return secret.length() >= 32 && supplied != null && MessageDigest.isEqual(
                secret.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8));
    }

    @Bean
    OpenAPI apiDocs() {
        SecurityScheme jwt = new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT");
        return new OpenAPI().components(new Components().addSecuritySchemes("jwt", jwt))
                .addSecurityItem(new SecurityRequirement().addList("jwt"));
    }
}
