package com.dash.ecommerce.backend.order.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dash.ecommerce.backend.order.dto.CreateOrderRequest;
import com.dash.ecommerce.backend.order.dto.OrderResponse;
import com.dash.ecommerce.backend.order.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/orders")
public class OrderController {
	
	private final OrderService orderService;
	
	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}
	
	@PostMapping
	public ResponseEntity<OrderResponse> placeOrder (@Valid @RequestBody CreateOrderRequest request){
		OrderResponse order = orderService.placeOrder(request.getAddressId());
		return ResponseEntity.status(HttpStatus.CREATED).body(order);
	}
	
	@GetMapping
	public List<OrderResponse> getMyOrders(){
		return orderService.getMyOrders();
	}
	
	@GetMapping("/{orderId}")
	public OrderResponse getMyOrder(@PathVariable Long orderId) {
		return orderService.getMyOrder(orderId);
	}
	
}
