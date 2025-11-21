package com.app.ecom.service;

import com.app.ecom.dto.OrderItemDTO;
import com.app.ecom.dto.OrderResponse;
import com.app.ecom.model.*;
import com.app.ecom.repository.CartItemRepository;
import com.app.ecom.repository.OrderRepository;
import com.app.ecom.repository.ProductRepository;
import com.app.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class OrderService {


    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final CartService cartService;

    public OrderResponse createOrder(Long userID) {

        // Validate User
        User user = userRepository.findById(userID)
                .orElse(null);
        if (user == null) {
            return null;   // user doesn't exist
        }

// Validate Cart Items
        List<CartItem> carts = cartItemRepository.findByUser(user);
        if (carts.isEmpty()) {
            return null;   // user has no cart items
        }

        // Calculate amount
        BigDecimal amount = carts.stream().map(CartItem::getPrice).reduce(BigDecimal.ZERO,BigDecimal::add);

        // Create Order
        Order order =new Order();
        order.setAmount(amount);
        order.setUser(user);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setItems(carts.stream().map(cartItem -> {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            return orderItem;
        }).toList());
        Order savedOrder = orderRepository.save(order);

        // Clear Cart
        cartService.clearCart(userID);

        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setId(order.getId());
        orderResponse.setAmount(savedOrder.getAmount());
        orderResponse.setItems(savedOrder.getItems().stream().map(orderItem -> {
            OrderItemDTO orderItemDTO = new OrderItemDTO();
            orderItemDTO.setId(orderItem.getId());
            orderItemDTO.setProductId(orderItem.getProduct().getId());
            orderItemDTO.setPrice(orderItem.getPrice());
            orderItemDTO.setQuantity(orderItem.getQuantity());
            return orderItemDTO;
        }).toList());
        orderResponse.setStatus(savedOrder.getStatus());
        orderResponse.setCreatedAt(savedOrder.getCreatedAt());

        return orderResponse;

    }
}
