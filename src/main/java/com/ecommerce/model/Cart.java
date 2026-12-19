package com.ecommerce.model;

import com.ecommerce.exception.base.BusinessException;
import com.ecommerce.exception.cart.CartItemNotFoundException;
import com.ecommerce.util.Identifiable;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class Cart implements Serializable, Identifiable {
    @Serial
    private static final long serialVersionUID = 4L;

    /* FIELDS */
    private final UUID id;
    private final UUID customerID;
    private final List<CartItem> items = new ArrayList<>();
    private final LocalDateTime createdAt;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Cart(Customer customer) {
        Objects.requireNonNull(customer, "Customer must not be null");
        this.id = UUID.randomUUID();
        this.customerID = customer.getId();
        this.createdAt = LocalDateTime.now();
    }
    /* CONSTRUCTOR */

    /* GETTERS */
    public UUID getId() {
        return id;
    }

    public UUID getCustomerID() {
        return customerID;
    }

    public synchronized List<CartItem> getItems() {
        return List.copyOf(items);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    /* GETTERS */

    /* METHODS */
    public synchronized void addToCart(CartItem cartItem) {
        Objects.requireNonNull(cartItem, "CartItem must not be null");

        Optional<CartItem> existingItem = this.items.stream().filter(
                item -> item.getProduct().getId().equals(cartItem.getProduct().getId())
        ).findFirst();

        if (existingItem.isPresent()) {
            CartItem currentCartItem = existingItem.get();
            currentCartItem.updateQuantity(
                    Math.addExact(
                            currentCartItem.getQuantity(),
                            cartItem.getQuantity()
                    )
            );
        } else
            this.items.add(cartItem);
    }

    public synchronized void removeFromCart(CartItem cartItem) {
        Objects.requireNonNull(cartItem, "CartItem must not be null");

        Optional<CartItem> existingItem = this.items.stream().filter(
                item -> item.getProduct().getId().equals(cartItem.getProduct().getId())
        ).findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            items.remove(item);
        } else
            throw new CartItemNotFoundException("CartItem not Found");
    }

    public synchronized void updateItemQuantity(CartItem cartItem, int quantity) {
        Objects.requireNonNull(cartItem, "CartItem must not be null");

        Optional<CartItem> existingItem = this.items.stream().filter(
                cartItem1 -> cartItem.getProduct().getId().equals(cartItem1.getProduct().getId())
        ).findFirst();

        if (existingItem.isPresent()) {
            if (quantity <= 0)
                this.removeFromCart(cartItem);
            else {
                existingItem.get().updateQuantity(quantity);
            }
        } else throw new CartItemNotFoundException("CartItem not found");
    }

    public synchronized void decreaseItemQuantity(CartItem item) {
        Objects.requireNonNull(item, "CartItem must not be null");

        CartItem cartItem = this.items.stream()
                .filter(cartItem1 -> cartItem1.getProduct().getId().equals(item.getProduct().getId()))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException("CartItem not found"));

        if (cartItem.getQuantity() == 1)
            items.remove(cartItem);
        else
            cartItem.decreaseQuantity();
    }

    public synchronized void decreaseItemQuantity(CartItem item, int count) {
        Objects.requireNonNull(item, "CartItem must not be null");

        if (count <= 0)
            throw new IllegalArgumentException("Quantity must be greater than ZERO");

        CartItem cartItem = this.items.stream()
                .filter(cartItem1 -> cartItem1.getProduct().getId().equals(item.getProduct().getId()))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException("CartItem not found"));

        if (cartItem.getQuantity() <= count)
            items.remove(cartItem);
        else
            cartItem.decreaseQuantity(count);
    }

    public synchronized void clearCart() {
        items.clear();
    }

    public synchronized BigDecimal getTotalAmount() {
        return items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public synchronized boolean isEmpty() {
        return items.isEmpty();
    }

    public synchronized int getItemCount() {
        return items.size();
    }

    public synchronized void returnCartItems(List<CartItem> restoredItems) {
        Objects.requireNonNull(restoredItems, "RestoredItems must not be null");
        if (restoredItems.isEmpty())
            throw new BusinessException("Restored Items must not be empty list");

        this.items.clear();
        this.items.addAll(restoredItems);
    }
    /* METHODS */

    /* SERIALIZATION */
    @Serial
    private synchronized void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
    /* SERIALIZATION */
}
