package com.ecommerce;

import com.ecommerce.model.*;
import com.ecommerce.model.enums.ProductStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Main {
    public static void main() {
        Admin admin = new Admin();
        Category category = new Category(UUID.randomUUID(), "Mobile", "This is mobile category");
        Address address0 = new Address(UUID.randomUUID(),"Iran", "Tehran", "Enghelab", 115588);
        Address address1 = new Address(UUID.randomUUID(),"United State", "Chicago", "Central", 125978);
        Address address2 = new Address(UUID.randomUUID(),"England", "Birmingham", "West Street", 664582);

        Customer customer = new Customer("Amirhossein", "Miraki",
                "amirhosseinmiraki@gmail.com", "dcsxc", new ArrayList<>(List.of(address0, address1, address2)));

        Product product1 = new Product("Iphone 12 pro max", "Made By apple", BigDecimal.valueOf(125.62),
                25, category, ProductStatus.ACTIVE);
        Product product2 = new Product("Samsung S25 Ultra", "Made By Samsung", BigDecimal.valueOf(115.35),
                15, category, ProductStatus.ACTIVE);

        CartItem cartItem2 = new CartItem(product1, 5);
        CartItem cartItem1 = new CartItem(product2, 3);
        customer.getCart().addToCart(cartItem2);
        customer.getCart().addToCart(cartItem1);
        customer.getCart().removeFromCart(cartItem1);
    }
}
