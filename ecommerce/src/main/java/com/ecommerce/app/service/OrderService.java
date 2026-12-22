package com.ecommerce.app.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.app.dto.OrderItemRequestDTO;
import com.ecommerce.app.dto.OrderRequestDTO;
import com.ecommerce.app.dto.OrderResponseDTO;
import com.ecommerce.app.entity.Customer;
import com.ecommerce.app.entity.Order;
import com.ecommerce.app.entity.OrderItem;
import com.ecommerce.app.entity.OrderStatus;
import com.ecommerce.app.entity.Product;
import com.ecommerce.app.event.OrderPlacedEvent;
import com.ecommerce.app.exception.ResourceNotFoundException;
import com.ecommerce.app.repository.CustomerRepository;
import com.ecommerce.app.repository.OrderRepository;
import com.ecommerce.app.repository.ProductRepository;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final CustomerRepository customerRepository;
	private final ProductRepository productRepository;
	private final InventoryService inventoryService;
	private final NotificationService notificationService;
	private final ApplicationEventPublisher eventPublisher;

	public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository,
			ProductRepository productRepository, InventoryService inventoryService, NotificationService notificationService,
			ApplicationEventPublisher eventPublisher) {
		this.orderRepository = orderRepository;
		this.customerRepository = customerRepository;
		this.productRepository = productRepository;
		this.inventoryService = inventoryService;
		this.notificationService = notificationService;
		this.eventPublisher = eventPublisher;
	}

	@Transactional
	public OrderResponseDTO createOrder(OrderRequestDTO dto) {

		Customer customer = customerRepository.findById(dto.getCustomerId())
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		if (dto.getItems() == null || dto.getItems().isEmpty()) {
			throw new RuntimeException("Order must contain at least one item");
		}

		Order order = new Order();
		order.setCustomer(customer);
		order.setStatus(dto.getStatus());

		double totalAmount = 0.0;

		for (OrderItemRequestDTO itemDto : dto.getItems()) {

			Product product = Optional.ofNullable(productRepository.findByIdForUpdate(itemDto.getProductId()))
					.orElseThrow(() -> new ResourceNotFoundException("Product not found"));

			if (product.getStock() < itemDto.getQuantity()) {
				throw new RuntimeException("Not enough stock for product:" + product.getName());
			}

			product.setStock(product.getStock() - itemDto.getQuantity());
			OrderItem orderItem = new OrderItem();
			orderItem.setProduct(product);
			orderItem.setQuantity(itemDto.getQuantity());
			orderItem.setPrice(product.getPrice());

			order.addItem(orderItem);

			totalAmount += product.getPrice() * itemDto.getQuantity();
		}

		order.setTotalAmount(totalAmount);

		Order saved = orderRepository.save(order);

		return mapToDTO(saved);
	}

	public List<OrderResponseDTO> getAllOrders() {
		return orderRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
	}

	public OrderResponseDTO getOrderById(Long id) {
		Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found"));

		return mapToDTO(order);
	}

	public void deleteOrder(Long id) {
		orderRepository.deleteById(id);
	}

	@Transactional(
			propagation = Propagation.REQUIRED, 
			isolation = Isolation.READ_COMMITTED, 
			rollbackFor = Exception.class)
	public Order placeOrder(Long customerId, Long productId, Integer quantity) {
			
		Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException(
                        "Customer not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException(
                        "Product not found"));
        
        inventoryService.reduceStock(productId, quantity);
        
        Order order = new Order();
        order.setCustomer(customer);
        order.setTotalAmount(product.getPrice() * quantity);
        order.setStatus(OrderStatus.PENDING);
        Order saved = orderRepository.save(order);
        
        notificationService.sendOrderConfirmation(saved);
        
        eventPublisher.publishEvent(new OrderPlacedEvent(saved));
        
		return saved;
	}

	private OrderResponseDTO mapToDTO(Order order) {

		List<Long> productIds = order.getItems().stream().map(item -> item.getProduct().getId())
				.collect(Collectors.toList());

		OrderResponseDTO dto = new OrderResponseDTO();

		dto.setId(order.getId());
		dto.setTotalAmount(order.getTotalAmount());
		dto.setCreatedAt(order.getCreatedAt());
		dto.setStatus(order.getStatus());

		dto.setCustomerId(order.getCustomer().getId());
		dto.setCustomerName(order.getCustomer().getName());

		dto.setProductIds(productIds);

		return dto;
	}
}