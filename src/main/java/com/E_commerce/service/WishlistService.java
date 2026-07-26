package com.E_commerce.service;

import com.E_commerce.model.Product;
import com.E_commerce.model.User;
import com.E_commerce.model.Wishlist;

public interface WishlistService {
    Wishlist createWishlist(User user);
    Wishlist getWishlistByUserId(User user);
    Wishlist addProductToWishlist(User user, Product product);

    Wishlist getProductToWishlist9(User user, Product product);
}
