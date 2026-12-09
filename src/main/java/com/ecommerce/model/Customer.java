package com.ecommerce.model;

import com.ecommerce.model.enums.UserRole;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Customer extends User{
    /* FIELDS */
    private List<Address> addresses;
    private Cart cart;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Customer(String firstName, String lastName, String email, String password, List<Address> addresses) {
        super(firstName, lastName, email, password, UserRole.CUSTOMER);
        if (addresses == null)
            this.returnNullException();

        if (addresses.stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Address must not be Null");

        this.addresses = new ArrayList<>(addresses);
        this.cart = new Cart(this);
    }
    /* CONSTRUCTOR */

    /* GETTERS */
    public Cart getCart() {
        return cart;
    }

    public List<Address> getAddresses() {
        return List.copyOf(addresses);
    }
    /* GETTERS */

    /* METHODS */
    public void addAddress(Address address) {
        if (address == null)
            this.returnNullException();
        else
            addresses.add(address);
    }

    public void removeAddress(Address address) {
        if (address == null)
            this.returnNullException();

        int currentAddressIndex = addresses.indexOf(address);

        if (currentAddressIndex != -1) {
            addresses.remove(currentAddressIndex);
            System.out.println("Address Deleted");
        } else
            System.out.println("Something Went Wrong");
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }
    /* METHODS */
}
