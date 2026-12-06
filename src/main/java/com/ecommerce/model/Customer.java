package com.ecommerce.model;

import com.ecommerce.model.enums.UserRole;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;

public class Customer extends User{
    private ArrayList<Address> addresses;
    private Cart cart;

    public Customer(String firstName, String lastName, String email, String password, ArrayList<Address> addresses) {
        super(firstName, lastName, email, password, UserRole.CUSTOMER);
        this.addresses = addresses;
        this.cart = new Cart(this,new ArrayList<>());
    }

    public void addAddress(Address address) {
        addresses.add(address);
    }

    public void removeAddress(Address address) {
        int currentAddressIndex = addresses.indexOf(address);

        if (currentAddressIndex != -1) {
            addresses.remove(currentAddressIndex);
            System.out.println("Address Deleted");
        } else
            System.out.println("Something Went Wrong");
    }

    public List<Address> getAddresses() {
        return List.copyOf(addresses);
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart() {
        this.cart = new Cart(this, new ArrayList<>());
    }
}
