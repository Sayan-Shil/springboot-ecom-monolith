package com.app.ecom.repository;

import com.app.ecom.model.CartItem;
import com.app.ecom.model.Product;
import com.app.ecom.model.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem,Long> {

//    @Query("SELECT c\n" +
//            "FROM CartItem c\n" +
//            "WHERE c.user = :user\n" +
//            "  AND c.product = :product\n")
    CartItem findByUserAndProduct(User user, Product product);

    @Transactional
    void deleteByUserAndProduct(User user, Product product);

    List<CartItem> findByUser(User user);

    @Transactional
    void deleteByUser(User user);
}
