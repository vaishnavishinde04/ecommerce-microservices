package com.app.Inventory.controller;

import com.app.Inventory.dto.StockItem;
import com.app.Inventory.service.ReservationService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/internal/reservations/{orderId}")
public class ReservationController {
    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reserve(@PathVariable Long orderId,
                        @RequestBody @NotEmpty List<@NotNull @Valid StockItem> items) {
        service.reserve(orderId, items);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@PathVariable Long orderId) {
        service.release(orderId);
    }
}
