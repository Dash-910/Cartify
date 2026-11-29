package com.dash.ecommerce.backend.order.exception;

public class EmptyCartException extends RuntimeException {
	
	public EmptyCartException() {
		super("Cannot place an order because cart is empty ");
	}
	
}
