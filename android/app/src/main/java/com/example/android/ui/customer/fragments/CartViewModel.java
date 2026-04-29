package com.example.android.ui.customer.fragments;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.data.model.order.CartItem;
import com.example.android.data.repository.CartRepository;

import java.util.List;

public class CartViewModel extends ViewModel {
    private final CartRepository cartRepository;

    public CartViewModel() {
        this.cartRepository = CartRepository.getInstance();
    }

    public LiveData<List<CartItem>> getCartItems() {
        return cartRepository.getCartItems();
    }

    public void removeFromCart(String productId) {
        cartRepository.removeFromCart(productId);
    }

    public void updateQuantity(String productId, int quantity) {
        if (quantity > 0) {
            cartRepository.updateQuantity(productId, quantity);
        } else {
            cartRepository.removeFromCart(productId);
        }
    }

    public double getTotalAmount() {
        return cartRepository.getTotalAmount();
    }

    public void clearCart() {
        cartRepository.clearCart();
    }
}
