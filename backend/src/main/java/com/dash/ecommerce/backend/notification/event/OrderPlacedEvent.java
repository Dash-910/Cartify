package com.dash.ecommerce.backend.notification.event;

import java.math.BigDecimal;

public record OrderPlacedEvent(String email, String name, Long orderId, BigDecimal totalAmount, String orderStatus) {

}
