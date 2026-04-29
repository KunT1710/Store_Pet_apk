package com.example.android.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.android.data.model.order.CartItem;
import com.example.android.data.model.product.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing the shopping cart (Local Memory implementation)
 */
public class CartRepository {

    private static CartRepository instance;
    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());

    private CartRepository() {}

    public static synchronized CartRepository getInstance() {
        if (instance == null) {
            instance = new CartRepository();
        }
        return instance;
    }

    public LiveData<List<CartItem>> getCartItems() {
        return cartItems;
    }

    public void addToCart(Product product, int quantity) {
        List<CartItem> currentItems = cartItems.getValue();
        if (currentItems == null) currentItems = new ArrayList<>();

        boolean found = false;
        for (CartItem item : currentItems) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }

        if (!found) {
            currentItems.add(new CartItem(product, quantity));
        }

        cartItems.setValue(currentItems);
    }

    public void removeFromCart(String productId) {
        List<CartItem> currentItems = cartItems.getValue();
        if (currentItems != null) {
            currentItems.removeIf(item -> item.getProduct().getId().equals(productId));
            cartItems.setValue(currentItems);
        }
    }

    public void updateQuantity(String productId, int quantity) {
        List<CartItem> currentItems = cartItems.getValue();
        if (currentItems != null) {
            for (CartItem item : currentItems) {
                if (item.getProduct().getId().equals(productId)) {
                    item.setQuantity(quantity);
                    break;
                }
            }
            cartItems.setValue(currentItems);
        }
    }

    public void clearCart() {
        cartItems.setValue(new ArrayList<>());
    }

    public double getTotalAmount() {
        List<CartItem> currentItems = cartItems.getValue();
        double total = 0;
        if (currentItems != null) {
            for (CartItem item : currentItems) {
                total += item.getTotalPrice();
            }
        }
        return total;
    }

    public int getItemCount() {
        List<CartItem> currentItems = cartItems.getValue();
        return currentItems != null ? currentItems.size() : 0;
    }
}
