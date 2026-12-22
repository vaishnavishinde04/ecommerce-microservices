package com.ecommerce.app.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.app.dto.CartItemRequestDTO;
import com.ecommerce.app.dto.CartItemResponseDTO;
import com.ecommerce.app.dto.CartRequestDTO;
import com.ecommerce.app.dto.CartResponseDTO;
import com.ecommerce.app.entity.Cart;
import com.ecommerce.app.entity.CartItem;
import com.ecommerce.app.entity.Customer;
import com.ecommerce.app.entity.Product;
import com.ecommerce.app.repository.CartItemRepository;
import com.ecommerce.app.repository.CartRepository;
import com.ecommerce.app.repository.CustomerRepository;
import com.ecommerce.app.repository.ProductRepository;

@Service
public class CartService {

	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;
	private final CustomerRepository customerRepository;
	private final ProductRepository productRepository;

	public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository,
			CustomerRepository customerRepository, ProductRepository productRepository) {
		this.cartRepository = cartRepository;
		this.cartItemRepository = cartItemRepository;
		this.customerRepository = customerRepository;
		this.productRepository = productRepository;
	}

	@Transactional
	public CartResponseDTO getCart(Long customerId) {
		Cart cart = getOrCreateCart(customerId);
		return mapToDTO(cart);
	}

	public CartResponseDTO addItem(Long customerId, CartItemRequestDTO request) {
		Cart cart = getOrCreateCart(customerId);
		Product product = productRepository.findById(request.getProductId())
				.orElseThrow(() -> new RuntimeException("Product not found"));

		if (product.getStock() < request.getQuantity()) {
			throw new RuntimeException("Insufficient stock. Available" + product.getStock());
		}

		Optional<CartItem> existingItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId());

		if (existingItem.isPresent()) {
			CartItem item = existingItem.get();
			Integer totalQualtity = item.getQuantity() + request.getQuantity();

			if (product.getStock() < totalQualtity) {
				throw new RuntimeException("Insufficient stock. Available" + product.getStock());
			}
			item.setQuantity(totalQualtity);
			cartItemRepository.save(item);

		} else {
			CartItem item = new CartItem();
			item.setProduct(product);
			item.setQuantity(request.getQuantity());
			cartItemRepository.save(item);
			cart.addItem(item);
		}
		Cart saved = cartRepository.save(cart);
		return mapToDTO(cart);

	}

	@Transactional
	public CartResponseDTO updateItemQuantity(Long customerId, Long itemId, Integer quantity) {

		Cart cart = getOrCreateCart(customerId);

		CartItem item = cartItemRepository.findById(itemId)
				.orElseThrow(() -> new RuntimeException("Cart item not found"));

		if (!item.getCart().getId().equals(cart.getId())) {
			throw new RuntimeException("Item does not belong to your cart");
		}

		if (item.getProduct().getStock() < quantity) {
			throw new RuntimeException("Insufficient stock. Available: " + item.getProduct().getStock());
		}

		if (quantity <= 0) {
			cart.removeItem(item);
		} else {
			item.setQuantity(quantity);
			cartItemRepository.save(item);
		}

		Cart saved = cartRepository.save(cart);
		return mapToDTO(saved);
	}

	@Transactional
	public CartResponseDTO removeItem(Long customerId, Long itemId) {

		Cart cart = getOrCreateCart(customerId);

		CartItem item = cartItemRepository.findById(itemId)
				.orElseThrow(() -> new RuntimeException("Cart item not found"));

		if (!item.getCart().getId().equals(cart.getId())) {
			throw new RuntimeException("Item does not belong to your cart");
		}

		cart.removeItem(item);
		Cart saved = cartRepository.save(cart);
		return mapToDTO(saved);
	}

	@Transactional
	public void clearCart(Long customerId) {
		Cart cart = getOrCreateCart(customerId);
		cart.getItems().clear();
		cartRepository.save(cart);
	}

	private Cart getOrCreateCart(Long customerId) {

		return cartRepository.findByCustomerId(customerId).orElseGet(() -> {
			Customer customer = customerRepository.findById(customerId)
					.orElseThrow(() -> new RuntimeException("customer not found with id" + customerId));
			Cart cart = new Cart();
			cart.setCustomer(customer);
			return cartRepository.save(cart);
		});

	}

	private CartResponseDTO mapToDTO(Cart cart) {

		CartResponseDTO dto = new CartResponseDTO();
		dto.setId(cart.getId());
		dto.setCustomerId(cart.getCustomer().getId());
		dto.setCustomerName(cart.getCustomer().getName());
		dto.setCreatedAt(cart.getCreatedAt());

		List<CartItemResponseDTO> itemDTOs = cart.getItems().stream().map(this::mapItemToDTO)
				.collect(Collectors.toList());

		dto.setItems(itemDTOs);

		double totalAmount = itemDTOs.stream().mapToDouble(CartItemResponseDTO::getSubTotal).sum();
		dto.setTotalAmount(totalAmount);

		int totalItems = itemDTOs.stream().mapToInt(CartItemResponseDTO::getQuantity).sum();
		dto.setTotalItems(totalItems);

		return dto;
	}

	private CartItemResponseDTO mapItemToDTO(CartItem item) {

		CartItemResponseDTO dto = new CartItemResponseDTO();
		dto.setId(item.getId());
		dto.setProductId(item.getProduct().getId());
		dto.setProductName(item.getProduct().getName());
		dto.setPrice(item.getProduct().getPrice());
		dto.setQuantity(item.getQuantity());
		dto.setSubTotal(item.getProduct().getPrice() * item.getQuantity());
		return dto;
	}
}
