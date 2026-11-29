package com.dash.ecommerce.backend.order.exception;

public class AddressNotFoundException extends RuntimeException {
	public AddressNotFoundException(Long addressId) {
		super("Address not found with id: " + addressId);
	}
}	
