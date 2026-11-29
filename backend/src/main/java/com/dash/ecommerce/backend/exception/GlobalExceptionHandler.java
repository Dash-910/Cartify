package com.dash.ecommerce.backend.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.dash.ecommerce.backend.auth.exception.AccessDeniedException;
import com.dash.ecommerce.backend.auth.exception.EmailAlreadyExistsException;
import com.dash.ecommerce.backend.auth.exception.InvalidCredentialsException;
import com.dash.ecommerce.backend.cart.exception.CartItemNotFoundException;
import com.dash.ecommerce.backend.cart.exception.CartNotFoundException;
import com.dash.ecommerce.backend.cart.exception.InsufficientStockException;
import com.dash.ecommerce.backend.product.exception.ProductNotFoundException;
import com.dash.ecommerce.backend.productgroup.exception.ProductGroupInUseException;
import com.dash.ecommerce.backend.productgroup.exception.ProductGroupNotFoundException;
import com.dash.ecommerce.backend.order.exception.AddressNotFoundException;
import com.dash.ecommerce.backend.order.exception.EmptyCartException;
import com.dash.ecommerce.backend.order.exception.OrderNotFoundException;
import com.dash.ecommerce.backend.order.exception.OrderStockException;




@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleProductNotFound(
            ProductNotFoundException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());

        return error;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(error.getField(), error.getDefaultMessage()));

        return errors;
    }
    
    @ExceptionHandler(ProductGroupNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleProductGroupNotFound(
            ProductGroupNotFoundException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());

        return error;
    }
    
    @ExceptionHandler(ProductGroupInUseException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleProductGroupInUse(
    		ProductGroupInUseException ex) {
    	Map<String, String> error = new HashMap<>();
    	error.put("error", ex.getMessage());
    	
    	return error;
    }
    
    @ExceptionHandler(InvalidCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> handleInvalidCredentials(
    		InvalidCredentialsException ex){
    	Map<String,String> error = new HashMap<>();
    	error.put("error", ex.getMessage());
    	
    	return error;
    }
    
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> handleAccessDenied(AccessDeniedException ex){
    	Map<String, String> error = new HashMap<>();
    	error.put("error", ex.getMessage());
    	return error;
    }
    
    @ExceptionHandler(EmailAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleEmailAlreadyExists(
    		EmailAlreadyExistsException ex){
    	Map<String,String> error = new HashMap<>();
    	error.put("error", ex.getMessage());
    	
    	return error;
    }
    
    @ExceptionHandler(CartNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleCartNotFound(CartNotFoundException ex){
    	return Map.of("error", ex.getMessage());
    }
    
    @ExceptionHandler(CartItemNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleCartItemNotFound(CartItemNotFoundException ex){
    	Map<String, String> error = new HashMap<>();
    	error.put("error", ex.getMessage());
    	
    	return error;
    }
    
    @ExceptionHandler(InsufficientStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleInsufficientStock(InsufficientStockException ex){
    	return Map.of("error", ex.getMessage());
    }
    
    @ExceptionHandler(AddressNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> AddressNotFoundException(AddressNotFoundException ex){
    	return Map.of("error", ex.getMessage());
    }
    
    @ExceptionHandler(EmptyCartException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> EmptyCartException(EmptyCartException ex){
    	return Map.of("error", ex.getMessage());
    }
    
    @ExceptionHandler(OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> OrderNotFoundException(OrderNotFoundException ex){
    	return Map.of("error", ex.getMessage());
    }
    
    @ExceptionHandler(OrderStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> OrderStockException(OrderStockException ex){
    	return Map.of("error", ex.getMessage());
    }
}