package com.dash.ecommerce.backend.notification.listener;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.dash.ecommerce.backend.notification.event.UserRegisteredEvent;
import com.dash.ecommerce.backend.notification.service.EmailService;

@Component
public class UserRegisteredEmailListener {
	
	private final EmailService emailService;
	
	public UserRegisteredEmailListener(EmailService emailService) {
		this.emailService = emailService;
	}
	
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onUserRegistered(UserRegisteredEvent event) {
		emailService.sendWelcomeEmail(event.email(), event.name());
	}
}
