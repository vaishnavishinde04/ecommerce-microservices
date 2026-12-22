package com.ecommerce.cart_service.repository;

import com.ecommerce.cart_service.entity.Cart;
import com.ecommerce.cart_service.entity.CartStatus;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface CartRepository extends JpaRepository<Cart, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Cart> findByIdAndCustomerId(Long id, Long customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Cart> findByCustomerIdAndStatus(Long customerId, CartStatus status);
}
