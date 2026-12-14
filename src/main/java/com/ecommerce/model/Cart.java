package com.ecommerce.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class Cart {
    /* FIELDS */
    private final UUID id;
    private final UUID customerID;
    private final List<CartItem> items = new ArrayList<>();
    private final LocalDateTime createdAt;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Cart(Customer customer) {
        if (customer == null)
            this.returnNullException();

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

    public List<CartItem> getItems() {
        return List.copyOf(items);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    /* GETTERS */

    /* METHODS */
    public void addToCart(CartItem cartItem) {
        if (cartItem == null)
            this.returnNullException();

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

        System.out.println("Item Added Successfully");
    }

    public synchronized void removeFromCart(CartItem cartItem) {
        if (cartItem == null)
            this.returnNullException();

        Optional<CartItem> existingItem = this.items.stream().filter(
                item -> item.getProduct().getId().equals(cartItem.getProduct().getId())
        ).findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            items.remove(item);
            System.out.println("Item Deleted");
        } else
            System.out.println("Item not Found");
    }

    public synchronized void updateItemQuantity(CartItem item, int quantity) {
        if (item == null)
            this.returnNullException();

        Optional<CartItem> existingItem = this.items.stream().filter(
                cartItem -> item.getProduct().getId().equals(cartItem.getProduct().getId())
        ).findFirst();

        if (existingItem.isPresent()) {
            if (quantity <= 0)
                this.removeFromCart(item);
            else {
                existingItem.get().updateQuantity(quantity);
                System.out.println("Item Quantity set's up");
            }
        } else
            System.out.println("Item not found");
    }

    public synchronized void decreaseItemQuantity(CartItem item) {
        if (item == null)
            this.returnNullException();

        CartItem cartItem = this.items.stream()
                .filter(cartItem1 -> cartItem1.getProduct().getId().equals(item.getProduct().getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));

        if (cartItem.getQuantity() == 1)
            items.remove(cartItem);
        else
            cartItem.decreaseQuantity();
    }

    public synchronized void decreaseItemQuantity(CartItem item, int count) {
        if (item == null)
            this.returnNullException();

        if (count <= 0)
            throw new IllegalArgumentException("Quantity must be greater than ZERO");

        CartItem cartItem = this.items.stream()
                .filter(cartItem1 -> cartItem1.getProduct().getId().equals(item.getProduct().getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));

        if (cartItem.getQuantity() <= count)
            items.remove(cartItem);
        else
            cartItem.decreaseQuantity(count);
    }

    public void clearCart() {
        items.clear();
    }

    public BigDecimal getTotalAmount() {
        return items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getItemCount() {
        return items.size();
    }

    public void returnCartItems(List<CartItem> restoredItems) {
        Objects.requireNonNull(restoredItems, "RestoredItems must not be null");
        if (restoredItems.isEmpty())
            throw new IllegalArgumentException("Restored Items must not be empty list");

        this.items.clear();
        this.items.addAll(restoredItems);
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }
    /* METHODS */
}
