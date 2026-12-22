package com.ecommerce.customer_service.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;

@Configuration
public class TokenConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    JwtEncoder encoder(@Value("${jwt.private-key}") Resource privateKey,
                       @Value("${spring.security.oauth2.resourceserver.jwt.public-key-location}") Resource publicKey)
            throws IOException {
        try (var pub = publicKey.getInputStream(); var key = privateKey.getInputStream()) {
            var rsa = new RSAKey.Builder(RsaKeyConverters.x509().convert(pub))
                    .privateKey(RsaKeyConverters.pkcs8().convert(key)).build();
            return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsa)));
        }
    }
}
