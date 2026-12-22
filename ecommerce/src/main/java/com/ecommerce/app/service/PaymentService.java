package com.ecommerce.app.service;

import java.net.Authenticator.RequestorType;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.app.dto.PaymentRequestDTO;
import com.ecommerce.app.dto.PaymentResponseDTO;
import com.ecommerce.app.entity.Order;
import com.ecommerce.app.entity.OrderStatus;
import com.ecommerce.app.entity.Payment;
import com.ecommerce.app.entity.PaymentStatus;
import com.ecommerce.app.event.PaymentCompletedEvent;
import com.ecommerce.app.repository.OrderRepository;
import com.ecommerce.app.repository.PaymentRepository;
import com.ecommerce.app.repository.ProductRepository;
import com.ecommerce.app.service.FakePaymentGateway.PaymentResult;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final OrderRepository orderRepository;
	private final ProductRepository productRepository;
	private final FakePaymentGateway fakePaymentGateway;

	public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository,
			ProductRepository productRepository, FakePaymentGateway fakePaymentGateway) {
		this.paymentRepository = paymentRepository;
		this.orderRepository = orderRepository;
		this.productRepository = productRepository;
		this.fakePaymentGateway = fakePaymentGateway;
	}

	@Autowired
	private ApplicationEventPublisher eventPublisher;

	@Transactional
	public PaymentResponseDTO initiatePayment(PaymentRequestDTO request) {

		Order order = orderRepository.findById(request.getOrderId())
				.orElseThrow(() -> new RuntimeException("Order not found with id: " + request.getOrderId()));

		if (order.getStatus() != OrderStatus.PENDING) {
			throw new RuntimeException("Cannot process payment. Order status is: " + order.getStatus());
		}

		if (paymentRepository.existsByOrderId(order.getId())) {
			Payment existing = paymentRepository.findByOrderId(order.getId()).get();

			if (existing.getStatus() == PaymentStatus.SUCCESS) {
				throw new RuntimeException("Payment already completed for this order");
			}
		}

		Payment payment = new Payment();
		payment.setOrder(order);
		payment.setAmount(order.getTotalAmount());
		payment.setPaymentMethod(request.getPaymentMethod());
		payment.setStatus(PaymentStatus.PENDING);
		payment.setTransactionId(generateTransactionId());

		PaymentResult result = fakePaymentGateway.process(request.getPaymentMethod(),
				request.getCardNumber(),
				request.getUpiId());

		if (result.isSuccess()) {
			payment.setStatus(PaymentStatus.SUCCESS);
			payment.setFailureReason(com.ecommerce.app.entity.PaymentFailureReason.NONE);

			order.setStatus(OrderStatus.CONFIRMED);
			orderRepository.save(order);

		} else {
			payment.setStatus(PaymentStatus.FAILED);
			payment.setFailureReason(result.getFailureReason());

			order.setStatus(OrderStatus.CANCELLED);
			orderRepository.save(order);
		}

		Payment saved = paymentRepository.save(payment);
		PaymentResponseDTO dto = mapToDTO(saved);
		dto.setMessage(result.getMessage());
		
		eventPublisher.publishEvent(new PaymentCompletedEvent(saved, result.isSuccess()));
		
		return dto;
	}

	public PaymentResponseDTO retryPayment(Long paymentId, PaymentRequestDTO request) {

		Payment payment = paymentRepository.findById(paymentId)
				.orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));

		if (payment.getStatus() != PaymentStatus.FAILED) {
			throw new RuntimeException("Only failed payments can be retried. Current status: " + payment.getStatus());
		}

		Order order = payment.getOrder();
		order.setStatus(OrderStatus.PENDING);
		orderRepository.save(order);

		PaymentResult result = fakePaymentGateway.process(request.getPaymentMethod(), request.getCardNumber(),
				request.getUpiId());

		if (result.isSuccess()) {
			payment.setStatus(PaymentStatus.SUCCESS);
			payment.setFailureReason(com.ecommerce.app.entity.PaymentFailureReason.NONE);

			order.setStatus(OrderStatus.CONFIRMED);
			orderRepository.save(order);

		} else {
			payment.setStatus(PaymentStatus.FAILED);
			payment.setFailureReason(result.getFailureReason());

			order.setStatus(OrderStatus.CANCELLED);
			orderRepository.save(order);
		}

		Payment saved = paymentRepository.save(payment);
		PaymentResponseDTO dto = mapToDTO(saved);
		dto.setMessage(result.getMessage());
		return dto;

	}

	public PaymentResponseDTO getPaymentById(Long id) {
		Payment payment = paymentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
		return mapToDTO(payment);
	}

	public PaymentResponseDTO getPaymentByOrderId(Long orderId) {

		Payment payment = paymentRepository.findByOrderId(orderId)
				.orElseThrow(() -> new RuntimeException("Payment not found with id: " + orderId));
		return mapToDTO(payment);
	}

	private String generateTransactionId() {
		return "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
	}

	private String maskCardNumber(String cardNumber) {
		String clean = cardNumber.replaceAll("\\s+", "");
		if (clean.length() < 4)
			return "****";
		return "**** **** **** " + clean.substring(clean.length() - 4);
	}

	private PaymentResponseDTO mapToDTO(Payment payment) {
		PaymentResponseDTO dto = new PaymentResponseDTO();
		dto.setId(payment.getId());
		dto.setOrderId(payment.getOrder().getId());
		dto.setAmount(payment.getAmount());
		dto.setStatus(payment.getStatus());
		dto.setPaymentMethod(payment.getPaymentMethod());
		dto.setFailureReason(payment.getFailureReason());
		dto.setTransactionId(payment.getTransactionId());
		dto.setMaskedCardNumber(payment.getMaskedCardNumber());
		dto.setCreatedAt(payment.getCreatedAt());
		dto.setUpdatedAt(payment.getUpdatedAt());
		return dto;
	}

}
