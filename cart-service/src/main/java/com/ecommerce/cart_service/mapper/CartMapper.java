package com.ecommerce.cart_service.mapper;

import com.ecommerce.cart_service.dto.*;
import com.ecommerce.cart_service.entity.Cart;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public final class CartMapper {
    private CartMapper() {}

    public static CartResponseDTO mapToDTO(Cart cart) {
        CartResponseDTO dto = new CartResponseDTO();
        dto.setRevision(cart.getRevision());
        dto.setCartId(cart.getId());
        dto.setCustomerId(cart.getCustomerId());
        dto.setStatus(cart.getStatus().name());

        List<CartItemDTO> itemDTOs = cart.getItems().stream().map(item -> {
            CartItemDTO itemDTO = new CartItemDTO();
            itemDTO.setProductId(item.getProductId());
            itemDTO.setProductName(item.getProductName());
            itemDTO.setProductPrice(item.getProductPrice());
            itemDTO.setQuantity(item.getQuantity());
            itemDTO.setSubtotal(item.getProductPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            return itemDTO;
        }).collect(Collectors.toList());

        dto.setItems(itemDTOs);
        dto.setTotalAmount(itemDTOs.stream()
                .map(CartItemDTO::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add));
        return dto;
    }
}
