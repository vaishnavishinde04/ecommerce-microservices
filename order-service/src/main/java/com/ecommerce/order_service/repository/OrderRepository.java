package com.ecommerce.order_service.repository;

import com.ecommerce.order_service.entity.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.transaction.annotation.Transactional;

public interface OrderRepository extends JpaRepository<PurchaseOrder, Long> {
    Optional<PurchaseOrder> findByCustomerIdAndRequestKey(long customerId, String requestKey);
    Optional<PurchaseOrder> findByIdAndCustomerId(Long id, long customerId);
    List<PurchaseOrder> findTop50ByCustomerIdOrderByIdDesc(long customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PurchaseOrder> findLockedById(Long id);

    @Query("select o.id from PurchaseOrder o where o.status in :states order by o.id")
    List<Long> unfinished(Collection<OrderStatus> states);

    List<PurchaseOrder> findTop50ByEventPendingTrueOrderByIdAsc();

    @Transactional
    @Modifying
    @Query("update PurchaseOrder o set o.eventPending = false where o.id = :id")
    void published(long id);
}
