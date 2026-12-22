package com.ecommerce.app.aspect;

import com.ecommerce.app.repository.OrderRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.ecommerce.app.dto.PaymentRequestDTO;
import com.ecommerce.app.entity.Order;

@Aspect
@Component
public class PaymentSecurityAspect {

    private final OrderRepository orderRepository;

	private static final Logger log = 
            LoggerFactory.getLogger(PaymentSecurityAspect.class);

    // max payment limit
    private static final Double MAX_PAYMENT_LIMIT = 500000.0;

	PaymentSecurityAspect(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

    // runs before initiatePayment method only
    @Before("execution(* com.ecommerce.app.service.PaymentService" +
            ".initiatePayment(..))")
    public void validatePaymentRequest(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof PaymentRequestDTO) {
                PaymentRequestDTO request = (PaymentRequestDTO) arg;

                // log payment attempt (never log card number!)
                log.info("PAYMENT ATTEMPT: orderId={}, method={}",
                        request.getOrderId(),
                        request.getPaymentMethod());

                // validate order id
                if (request.getOrderId() == null) {
                    throw new RuntimeException(
                            "Security: Order id cannot be null");
                }
                
                //validate payment
                Order order = orderRepository.findById(request.getOrderId()).orElseThrow(() ->
                new RuntimeException("Order not found"));
                if(order.getTotalAmount() > MAX_PAYMENT_LIMIT) {
                	throw new RuntimeException(
                            "Payment exceeds maximum limit");
                }
            }
        }
    }
}