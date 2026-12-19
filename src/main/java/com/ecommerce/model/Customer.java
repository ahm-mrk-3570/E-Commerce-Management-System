package com.ecommerce.model;

import com.ecommerce.exception.base.ResourceNotFoundException;
import com.ecommerce.model.enums.UserRole;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Customer extends User implements Serializable {
    @Serial
    private static final long serialVersionUID = 7L;

    /* FIELDS */
    private final List<Address> addresses;
    private final Cart cart;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Customer(String firstName, String lastName, String email, String password, List<Address> addresses) {
        super(firstName, lastName, email, password, UserRole.CUSTOMER);
        Objects.requireNonNull(addresses, "Addresses field must not be null");

        if (addresses.stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Address must not be Null");

        this.addresses = new ArrayList<>(addresses);
        this.cart = new Cart(this);
    }
    /* CONSTRUCTOR */

    /* GETTERS */
    public synchronized Cart getCart() {
        return cart;
    }

    public synchronized List<Address> getAddresses() {
        return List.copyOf(addresses);
    }
    /* GETTERS */

    /* METHODS */
    public synchronized void addAddress(Address address) {
        Objects.requireNonNull(address, "Address must not be null");
        addresses.add(address);
    }

    public synchronized void removeAddress(Address address) {
        Objects.requireNonNull(address, "Address must not be null");

        Address existingAddress = addresses
                .stream()
                .filter(address1 -> address1.id().equals(address.id()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        addresses.remove(existingAddress);
    }
    /* METHODS */

    /* SERIALIZATION */
    @Serial
    private synchronized void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
    /* SERIALIZATION */
}
