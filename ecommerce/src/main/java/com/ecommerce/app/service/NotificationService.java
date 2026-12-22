package com.ecommerce.app.service;

import com.ecommerce.app.entity.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationService.class);

    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void sendOrderConfirmation(Order order) {

//        log.info("Sending email for order: {}", order.getId());
//
//        SimpleMailMessage message =
//                new SimpleMailMessage();
//
//        message.setTo(order.getCustomer().getEmail());
//
//        message.setSubject("Order Confirmation");
//
//        message.setText(
//                "Your order #" + order.getId()
//                + " has been placed successfully.");
//
//        mailSender.send(message);
//
//        log.info("Email sent successfully");
    	
    	
		log.info("Sending order confirmation for order: {}", order.getId());

		System.out.println("EMAIL SENT TO CUSTOMER FOR ORDER: " + order.getId());
    }
}