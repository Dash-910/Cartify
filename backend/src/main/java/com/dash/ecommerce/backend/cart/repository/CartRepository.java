package com.dash.ecommerce.backend.cart.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dash.ecommerce.backend.cart.entity.Cart;

import jakarta.persistence.LockModeType;

public interface CartRepository extends JpaRepository <Cart, Long> {
	
	Optional<Cart> findByUserId(Long userId);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT c FROM Cart c WHERE c.user.id = :userId")
	Optional<Cart> findByUserIdForUpdate(@Param("userId") Long userId);
	
}
