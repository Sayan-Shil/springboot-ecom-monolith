package com.app.ecom.controller;

import com.app.ecom.dto.CartItemRequest;
import com.app.ecom.dto.CartItemResponse;
import com.app.ecom.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/carts")
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<String> addToCart(
            @RequestHeader("X-USER-ID") String userID,
            @RequestBody CartItemRequest request
    ) {
        if (!cartService.addToCart(Long.valueOf(userID), request)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Product Not Found Or Cart is not sufficient");
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<String> deleteFromCart(
            @RequestHeader("X-USER-ID") String userID,
            @PathVariable Long productId
    ) {
        if (!cartService.deleteFromCart(Long.valueOf(userID), productId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Product Not Found");
        }
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> fetchCartFromUser(
            @RequestHeader("X-USER-ID") String userID
    ){
        List<CartItemResponse> response = cartService.fetchCartFromUser(Long.valueOf(userID));
        return ResponseEntity.ok(response);
    }
}
