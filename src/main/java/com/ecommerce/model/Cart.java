package com.ecommerce.model;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class Cart {
    /* FIELDS */
    private UUID id;
    private UUID customerID;
    private ArrayList<CartItem> items;
    private LocalDateTime createdAt;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Cart(Customer customer, ArrayList<CartItem> items) {
        this.id = UUID.randomUUID();
        this.customerID = customer.getId();
        this.items = items;
        this.createdAt = LocalDateTime.now();
    }
    /* CONSTRUCTOR */

    /* METHODS */
    public UUID getId() {
        return id;
    }

    public UUID getCustomerID() {
        return customerID;
    }

    public List<CartItem> getItems() { return List.copyOf(items); }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void addToCart(CartItem cartItem) {
        this.items.add(cartItem);
        System.out.println("Item Added Successfully");
    }

    public void removeFromCart(CartItem cartItem) {
        int currentItemIndex = items.indexOf(cartItem);

        if (currentItemIndex != -1) {
            items.remove(currentItemIndex);
            System.out.println("Item Deleted");
        } else
            System.out.println("Item not Found");
    }

    public void updateItemQuantity(CartItem item, int quantity) {
        int itemIndex = items.indexOf(item);
        if (itemIndex != -1) {
            if (quantity == 0)
                items.remove(itemIndex);
            else {
                items.get(itemIndex).updateQuantity(quantity);
                System.out.println("Item Quantity set's up");
            }
        } else
            System.out.println("Item not found");
    }

    public void clearCart() {
        items.clear();
    }

    public BigDecimal getTotalAmount() {
        BigDecimal totalAmount = items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalAmount;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getItemCount() {
        return items.size();
    }

    public void checkout() {
        /* Logic */
    }
    /* METHODS */
}
