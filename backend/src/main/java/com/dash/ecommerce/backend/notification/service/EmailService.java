package com.dash.ecommerce.backend.notification.service;

import java.math.BigDecimal;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
	
	private final JavaMailSender mailSender;
	
	public EmailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}
	
	public void sendWelcomeEmail(String recipientEmail, String recipientName) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(recipientEmail);
		message.setSubject("Welcome to Cartify");
		message.setText(
				"Hi " + recipientName + ",\n\n" 
				+ "Welcome to Cartify! Your account has been created sucessfully."
				);
		message.setFrom("support@Cartify.com");
		mailSender.send(message);
	}
	
	public void sendOrderPlacedEmail(String recipentEmail, String recipentName, Long orderId, BigDecimal totalAmount, String status) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(recipentEmail);
		message.setSubject("Your Cartify order #" + orderId + " has been receieved");
		message.setText(
				"Hi " + recipentName + ",\n\n"
				+ "Thank you for shopping with Cartify! We've received your order #" + orderId+".\n\n"
				+"\n\n"
				+"Order Total: " + "" + totalAmount +"\n\n"
				+"Status: " + "" + status + "\n\n"
				+"\n\n"
				+"We'll confirm your order once your payment has been completed. You can review your order details in your Cartify account. \n\n"
				+"\n\n"
				+"Thanks,\n\n"
				+"The Cartify Team"
				);
		message.setFrom("support@Cartify.com");
		mailSender.send(message);
		
	}
}
