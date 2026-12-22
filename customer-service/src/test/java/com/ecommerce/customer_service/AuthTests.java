package com.ecommerce.customer_service;

import com.ecommerce.customer_service.repository.CustomerRepository;
import java.nio.file.*;
import java.security.KeyPairGenerator;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.*;
import java.time.Instant;
import org.springframework.test.context.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@SpringBootTest
class AuthTests {

    @DynamicPropertySource
    static void keys(DynamicPropertyRegistry registry) throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        var pair = generator.generateKeyPair();
        String pub = pem("PUBLIC", pair.getPublic().getEncoded());
        String key = pem("PRIVATE", pair.getPrivate().getEncoded());
        registry.add("spring.security.oauth2.resourceserver.jwt.public-key-location", () -> pub);
        registry.add("jwt.private-key", () -> key);
    }

    private static String pem(String type, byte[] bytes) throws Exception {
        Path file = Files.createTempFile("test", ".pem");
        file.toFile().deleteOnExit();
        Files.writeString(file, "-----BEGIN " + type + " KEY-----\n" + Base64.getMimeEncoder().encodeToString(bytes)
                + "\n-----END " + type + " KEY-----\n");
        return file.toUri().toString();
    }

    @Autowired WebApplicationContext context;
    @Autowired CustomerRepository customers;
    @Autowired JwtDecoder decoder;
    @Autowired JwtEncoder encoder;

    @Test
    void rejectsExpiredTokens() {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().subject("10").claim("scope", "CUSTOMER")
                .issuedAt(now.minusSeconds(300)).expiresAt(now.minusSeconds(180)).build();
        String token = encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtValidationException.class);
    }

    @Autowired JsonMapper json;

    @Test
    void registrationAndLoginUseHashedPasswordsAndSignedCustomerTokens() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        String body = """
                {"email":"user@example.org","password":"example1234","role":"ADMIN"}
                """;
        mvc.perform(post("/auth/register").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/auth/register").contentType("application/json").content(body))
                .andExpect(status().isCreated());
        var user = customers.findByEmail("user@example.org").orElseThrow();
        assertThat(user.getPasswordHash()).startsWith("$2");
        mvc.perform(post("/auth/login").contentType("application/json").content(body.replace("1234","5678")))
                .andExpect(status().isUnauthorized());
        var response = mvc.perform(post("/auth/login").contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn().getResponse();
        var jwt = decoder.decode(json.readTree(response.getContentAsString()).get("accessToken").asString());
        assertThat(jwt.getSubject()).isEqualTo(user.getId().toString());
        assertThat(jwt.getClaimAsString("scope")).isEqualTo("CUSTOMER");
        assertThat(jwt.getExpiresAt()).isAfter(jwt.getIssuedAt());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

}
