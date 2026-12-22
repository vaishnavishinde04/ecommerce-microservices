package com.app.Inventory.service;

import com.app.Inventory.dto.StockItem;
import com.app.Inventory.entity.Inventory;
import com.app.Inventory.entity.Reservation;
import com.app.Inventory.repository.*;
import jakarta.persistence.EntityManager;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class ReservationService {
    private final InventoryRepository inventory;
    private final ReservationRepository reservations;
    private final EntityManager entityManager;

    public ReservationService(InventoryRepository inventory, ReservationRepository reservations,
                              EntityManager entityManager) {
        this.inventory = inventory;
        this.reservations = reservations;
        this.entityManager = entityManager;
    }

    @Transactional
    public void reserve(Long orderId, List<StockItem> items) {
        // Always lock products in the same order, including during cancellation.
        var quantities = new TreeMap<Long, Integer>();
        for (StockItem item : items) {
            if (quantities.put(item.productId(), item.quantity()) != null) {
                throw new ResponseStatusException(BAD_REQUEST, "Duplicate product");
            }
        }
        var existing = reservations.findByOrderId(orderId);
        if (existing.isPresent()) {
            if (existing.get().isReleased() || !existing.get().quantities().equals(quantities)) {
                throw new ResponseStatusException(CONFLICT, "Invalid reservation replay");
            }
            return;
        }
        // Insert only. A concurrent duplicate must roll back instead of merging.
        entityManager.persist(new Reservation(orderId, quantities));
        entityManager.flush();
        quantities.forEach((id, quantity) -> {
            Inventory row = lock(id);
            if (row.getStock() < quantity) {
                throw new ResponseStatusException(CONFLICT, "Insufficient stock");
            }
            row.setStock(row.getStock() - quantity);
        });
    }

    @Transactional
    public void release(Long orderId) {
        var reservation = reservations.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Reservation not found"));
        if (reservation.isReleased()) return;
        new TreeMap<>(reservation.quantities()).forEach((id, quantity) -> {
            Inventory row = lock(id);
            row.setStock(Math.addExact(row.getStock(), quantity));
        });
        reservation.release();
    }

    private Inventory lock(Long id) {
        return inventory.findByProductId(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Stock not found"));
    }
}
