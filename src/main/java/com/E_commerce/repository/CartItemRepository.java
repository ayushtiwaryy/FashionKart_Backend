package com.E_commerce.repository;

import com.E_commerce.model.Cart;
import com.E_commerce.model.CartItem;
import com.E_commerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem,Long> {

    CartItem findByCartAndProductAndSize(Cart cart, Product product,String size);
}
