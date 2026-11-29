package com.dash.ecommerce.backend.order.exception;

public class OrderNotFoundException extends RuntimeException {
	
	public OrderNotFoundException(Long orderId) {
		super("Order not found with Id : " + orderId);
	}
	
}
