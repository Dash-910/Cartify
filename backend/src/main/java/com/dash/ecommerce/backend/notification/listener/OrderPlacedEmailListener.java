package com.dash.ecommerce.backend.notification.listener;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.dash.ecommerce.backend.notification.event.OrderPlacedEvent;
import com.dash.ecommerce.backend.notification.service.EmailService;

@Component
public class OrderPlacedEmailListener {
	
	private EmailService emailService;
	
	public OrderPlacedEmailListener(EmailService emailService) {
		this.emailService = emailService;
	}
	
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onOrderPlaced(OrderPlacedEvent event) {
		emailService.sendOrderPlacedEmail(event.email(), event.name(), event.orderId(), event.totalAmount(), event.orderStatus());
	}
	
}
