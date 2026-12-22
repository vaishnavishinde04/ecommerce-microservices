package com.app.Inventory;

import com.app.Inventory.dto.StockItem;
import com.app.Inventory.repository.InventoryRepository;
import com.app.Inventory.service.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
class InventoryApplicationTests {

    @Autowired InventoryService stock;
    @Autowired ReservationService reservations;
    @Autowired InventoryRepository rows;

    @Test
    void twoBuyersCannotTakeTheSameLastItem() throws Exception {
        stock.setupStock(15L, 1);
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> tryReserve(42L));
            var second = pool.submit(() -> tryReserve(43L));
            assertThat(List.of(first.get(), second.get())).containsExactlyInAnyOrder(true, false);
        }
        assertThat(rows.findById(15L).orElseThrow().getStock()).isZero();
    }

    private boolean tryReserve(long orderId) {
        try {
            reservations.reserve(orderId, List.of(new StockItem(15, 1)));
            return true;
        } catch (ResponseStatusException ex) {
            assertThat(ex.getStatusCode().value()).isEqualTo(409);
            return false;
        }
    }

    @Test
    void lastItemShortageRollsBackFirstDeduction() {
        stock.setupStock(10L, 5);
        stock.setupStock(11L, 0);
        var lines = List.of(new StockItem(10, 3), new StockItem(11, 1));
        assertThatThrownBy(() -> reservations.reserve(30L, lines)).isInstanceOf(ResponseStatusException.class);
        assertThat(rows.findById(10L).orElseThrow().getStock()).isEqualTo(5);
    }

    @Test
    void reserveAndReleaseAreIdempotent() {
        stock.setupStock(12L, 6);
        var lines = List.of(new StockItem(12, 4));
        reservations.reserve(31L, lines);
        reservations.reserve(31L, lines);
        assertThat(rows.findById(12L).orElseThrow().getStock()).isEqualTo(2);
        reservations.release(31L);
        reservations.release(31L);
        assertThat(rows.findById(12L).orElseThrow().getStock()).isEqualTo(6);
        assertThatThrownBy(() -> reservations.reserve(31L, lines)).isInstanceOf(ResponseStatusException.class);
    }

}
