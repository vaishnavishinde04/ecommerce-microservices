package com.ecommerce.product_service.config;

import com.ecommerce.product_service.dto.ProductResponseDTO;
import feign.RequestInterceptor;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.*;
import org.springframework.cache.interceptor.*;
import org.springframework.context.annotation.*;
import org.springframework.data.redis.cache.*;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@Configuration
@EnableCaching
public class ProductConfig implements CachingConfigurer {
    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory redis, @Value("${products.ttl}") Duration ttl) {
        var serializer = new JacksonJsonRedisSerializer<>(ProductResponseDTO.class);
        var config = RedisCacheConfiguration.defaultCacheConfig().entryTtl(ttl)
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));
        return RedisCacheManager.builder(redis).cacheDefaults(config).transactionAware().build();
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }

    @Bean
    RequestInterceptor inventoryAuthorization() {
        return request -> {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwt) {
                request.header("Authorization", "Bearer " + jwt.getToken().getTokenValue());
            }
        };
    }
}
