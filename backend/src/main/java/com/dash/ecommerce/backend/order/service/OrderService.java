package com.dash.ecommerce.backend.order.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.dash.ecommerce.backend.auth.exception.AccessDeniedException;
import com.dash.ecommerce.backend.cart.entity.Cart;
import com.dash.ecommerce.backend.cart.entity.CartItem;
import com.dash.ecommerce.backend.cart.repository.CartRepository;
import com.dash.ecommerce.backend.notification.event.OrderPlacedEvent;
import com.dash.ecommerce.backend.notification.event.UserRegisteredEvent;
import com.dash.ecommerce.backend.order.dto.OrderAddressResponse;
import com.dash.ecommerce.backend.order.dto.OrderItemResponse;
import com.dash.ecommerce.backend.order.dto.OrderResponse;
import com.dash.ecommerce.backend.order.entity.Order;
import com.dash.ecommerce.backend.order.entity.OrderAddress;
import com.dash.ecommerce.backend.order.entity.OrderItem;
import com.dash.ecommerce.backend.order.exception.AddressNotFoundException;
import com.dash.ecommerce.backend.order.exception.EmptyCartException;
import com.dash.ecommerce.backend.order.exception.OrderNotFoundException;
import com.dash.ecommerce.backend.order.exception.OrderStockException;
import com.dash.ecommerce.backend.order.repository.OrderRepository;
import com.dash.ecommerce.backend.product.entity.Product;
import com.dash.ecommerce.backend.product.exception.ProductNotFoundException;
import com.dash.ecommerce.backend.product.repository.ProductRepository;
import com.dash.ecommerce.backend.user.entity.Address;
import com.dash.ecommerce.backend.user.entity.User;
import com.dash.ecommerce.backend.user.repository.AddressRepository;
import com.dash.ecommerce.backend.user.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
	
	private static final Logger log = LoggerFactory.getLogger(OrderService.class);
	
	private final OrderRepository orderRepository;
	private final CartRepository cartRepository;
	private final ProductRepository productRepository;
	private final AddressRepository addressRepository;
	private final UserRepository userRepository;
	private final ApplicationEventPublisher eventPublisher;
	
	public OrderService (
			OrderRepository orderRepository,
			CartRepository cartRepository,
			ProductRepository productRepository,
			AddressRepository addressRepository,
			UserRepository userRepository,
			ApplicationEventPublisher eventPublisher
			) {
		this.orderRepository = orderRepository;
		this.cartRepository = cartRepository;
		this.productRepository = productRepository;
		this.addressRepository = addressRepository;
		this.userRepository = userRepository;
		this.eventPublisher = eventPublisher;
	}
	
	@Transactional 
	public OrderResponse placeOrder(Long addressId) {
		User user = getAuthenticatedUser();
		
		Address address = addressRepository.findById(addressId)
				.filter(found -> found.getUser() != null && found.getUser().getId().equals(user.getId()))
				.orElseThrow(() -> new AddressNotFoundException(addressId));
		
		Cart cart = cartRepository.findByUserIdForUpdate(user.getId()).orElseThrow(EmptyCartException::new);
		
		if(cart.getItems().isEmpty()) {
			throw new EmptyCartException();
		}
		
		Order order = new Order(user, 
				new OrderAddress(
						address.getFullName(),
						address.getPhoneNumber(),
						address.getAddressLine1(),
						address.getAddressLine2(),
						address.getCity(),
						address.getState(),
						address.getPostalCode(),
						address.getCountry()));
		
		BigDecimal totalAmount = BigDecimal.ZERO;
		
		List<CartItem> cartItems = cart.getItems().stream().sorted(Comparator.comparing(item -> item.getProduct().getId())).toList();
		
		for (CartItem cartItem : cartItems) {
			Long productId = cartItem.getProduct().getId();
			
			Product product = productRepository.findByIdForUpdate(productId).orElseThrow(()-> new ProductNotFoundException(productId));
			
			int quantity = cartItem.getQuantity();
			int availableStock = product.getStock() == null ? 0 : product.getStock();
			
			if(quantity > availableStock) {
				throw new OrderStockException("Product" + productId + " has only " + availableStock + " units available" );
			}
			
			BigDecimal unitPrice = product.getPrice();
			BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
			
			OrderItem orderItem = new OrderItem(product.getId(), product.getName(), unitPrice, quantity);
			
			order.addItem(orderItem);
			totalAmount = totalAmount.add(lineTotal);
			
			product.setStock(availableStock - quantity);
			
		}
				
		order.setTotalAmount(totalAmount);
		Order savedOrder = orderRepository.save(order);
		
		cart.clearItems();
		
		log.info("Order placed: orderId={}, userId={}, totalAmount={}", savedOrder.getId(), user.getId(), savedOrder.getTotalAmount());
		
		eventPublisher.publishEvent(
				new OrderPlacedEvent(user.getEmail(),user.getName(), savedOrder.getId(), savedOrder.getTotalAmount(), savedOrder.getStatus().name())
		);
		
		return toResponse(savedOrder);
	}
	
	@Transactional(readOnly = true)
	public List<OrderResponse> getMyOrders(){
		User user = getAuthenticatedUser();
		
		return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream().map(this::toResponse).toList();
		
	}
	
	@Transactional(readOnly = true)
	public OrderResponse getMyOrder(Long orderId) {
		User user = getAuthenticatedUser();
		
		Order order = orderRepository.findByIdAndUserId(orderId, user.getId()).orElseThrow(()-> new OrderNotFoundException(orderId));
		
		return toResponse(order);
	}
	
	
	private User getAuthenticatedUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		
		if(authentication == null || !authentication.isAuthenticated() 
				|| authentication.getPrincipal() == null || "anonymousUser".equals(authentication.getPrincipal())) {
			throw new AccessDeniedException("Authentication is required");
		}
		return userRepository.findByEmail(authentication.getName()).orElseThrow(()-> new AccessDeniedException("Authenticated user was not found"));
	}
	
	private OrderResponse toResponse(Order order) {
		List<OrderItemResponse> items = order.getItems().stream()
				.map(item-> {
					BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
					
					return new OrderItemResponse(item.getProductId(),item.getProductName(),item.getUnitPrice(),item.getQuantity(),lineTotal);
				}).toList();
		
		OrderAddress address = order.getShippingAddress();
		
		OrderAddressResponse addressResponse = new OrderAddressResponse(
				address.getFullName(),
				address.getPhoneNumber(),
				address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry());

		return new OrderResponse(order.getId(),order.getStatus(),order.getTotalAmount(),addressResponse,items,order.getCreatedAt());
				
	}
	
}
