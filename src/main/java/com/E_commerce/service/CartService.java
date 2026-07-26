package com.E_commerce.service;

import com.E_commerce.model.Cart;
import com.E_commerce.model.CartItem;
import com.E_commerce.model.Product;
import com.E_commerce.model.User;

public interface CartService {
    public CartItem addCartItem(User user, Product product, String size, int quantity);
    public Cart findUserCart(User user);
}
