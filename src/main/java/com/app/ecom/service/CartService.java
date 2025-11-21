package com.app.ecom.service;

import com.app.ecom.dto.CartItemRequest;
import com.app.ecom.dto.CartItemResponse;
import com.app.ecom.model.CartItem;
import com.app.ecom.model.Product;
import com.app.ecom.model.User;
import com.app.ecom.repository.CartItemRepository;
import com.app.ecom.repository.ProductRepository;
import com.app.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;


    public boolean addToCart(Long userID, CartItemRequest request) {

        // Look For product
        Optional<Product> opt = productRepository.findById(request.getProductId());
        if (opt.isEmpty()) {
            return false;
        } else {
            Product product = opt.get();
            if (request.getQuantity() > product.getStockQuantity()) {
                return false;
            }

            Optional<User> optionalUser = userRepository.findById(userID);
            if (optionalUser.isEmpty()) {
                return false;
            }
            User user = optionalUser.get();
            CartItem existingCartItem = cartItemRepository.findByUserAndProduct(user, product);
            if (existingCartItem != null) {
                existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
                existingCartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
                cartItemRepository.save(existingCartItem);
            } else {
                CartItem cartItem = new CartItem();
                cartItem.setQuantity(request.getQuantity());
                cartItem.setUser(user);
                cartItem.setProduct(product);
                cartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
                cartItemRepository.save(cartItem);
            }

            return true;

        }
    }

    public boolean deleteFromCart(Long userId, Long productId) {
        Optional<User> optUser = userRepository.findById(userId);
        Optional<Product> optProduct = productRepository.findById(productId);

        if (optUser.isPresent() && optProduct.isPresent()) {
            cartItemRepository.deleteByUserAndProduct(optUser.get(), optProduct.get());
            return true;
        }

        return false;
    }


    public List<CartItemResponse> fetchCartFromUser(Long userID) {

        User user = userRepository.findById(userID)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<CartItem> carts = cartItemRepository.findByUser(user);

        return carts.stream()
                .map(cartItem -> {
                    CartItemResponse resp = new CartItemResponse();
                    resp.setId(cartItem.getId());
                    resp.setUserId(cartItem.getUser().getId());
                    resp.setProduct(cartItem.getProduct());
                    resp.setQuantity(cartItem.getQuantity());
                    resp.setPrice(cartItem.getPrice());
                    return resp;
                })
                .toList();
    }


    public void clearCart(Long userID) {
        userRepository.findById(userID).ifPresent(cartItemRepository::deleteByUser);
    }
}
