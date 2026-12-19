package com.ecommerce.serialization;

import com.ecommerce.discount.Discount;
import com.ecommerce.model.*;
import com.ecommerce.model.enums.*;
import com.ecommerce.util.MapValidation;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

public class DataSerializer {
    private final Path path;

    public DataSerializer(Path path) {
        Objects.requireNonNull(path, "Path must not be null");
        this.path = path;
    }

    public void save(ApplicationData data) {
        Objects.requireNonNull(data, "Data must not be null");
        Path temp;
        Path absolutePath = path.toAbsolutePath();
        Path directory = absolutePath.getParent();

        try {
            Files.createDirectories(directory);
            temp = Files.createTempFile(directory, "application-data-", ".tmp");
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create directories for application data", e);
        }

        try (ObjectOutputStream outputStream = new ObjectOutputStream(Files.newOutputStream(temp))) {
            outputStream.writeObject(data);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ex) {
                e.addSuppressed(ex);
            }
            throw new IllegalStateException("Failed to save application data", e);
        }

        try {
            Files.move(temp, absolutePath, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ex) {
                e.addSuppressed(ex);
            }
            throw new IllegalStateException("Failed to save application data", e);
        }
    }

    public ApplicationData load() throws IOException {
        try (ObjectInputStream inputStream = new ObjectInputStream(Files.newInputStream(path))) {
            inputStream.setObjectInputFilter(info -> {
                Class<?> serialClass = info.serialClass();

                if (info.depth() > 20) {
                    System.out.println("Rejected: Maximum depth exceeded: " + info.depth());
                    return ObjectInputFilter.Status.REJECTED;
                }

                if (info.references() > 10_000) {
                    System.out.println("Rejected: Maximum references exceeded: " + info.references());
                    return ObjectInputFilter.Status.REJECTED;
                }

                if (info.streamBytes() > 10_000_000) {
                    System.out.println("Rejected: Maximum stream bytes exceeded: " + info.streamBytes());
                    return ObjectInputFilter.Status.REJECTED;
                }

                if (info.arrayLength() > 10_000) {
                    System.out.println("Rejected: Maximum array length exceeded: " + info.arrayLength());
                    return ObjectInputFilter.Status.REJECTED;
                }

                if (serialClass == null)
                    return ObjectInputFilter.Status.UNDECIDED;

                if (serialClass.isArray()) {
                    Class<?> componentType = serialClass.getComponentType();

                    if (componentType.isPrimitive()) {
                        return ObjectInputFilter.Status.ALLOWED;
                    }

                    if (componentType == Object.class) {
                        return ObjectInputFilter.Status.ALLOWED;
                    }

                    while (componentType.isArray()) {
                        componentType = componentType.getComponentType();
                    }

                    if (componentType.isPrimitive()) {
                        return ObjectInputFilter.Status.ALLOWED;
                    }

                    if (componentType == Object.class ||
                            componentType == String.class ||
                            componentType == UUID.class ||
                            componentType == BigDecimal.class ||
                            componentType == BigInteger.class ||
                            componentType == Product.class ||
                            componentType == User.class ||
                            componentType == Cart.class ||
                            componentType == Category.class ||
                            componentType == Discount.class ||
                            componentType == Order.class ||
                            componentType == Payment.class ||
                            componentType == OrderItem.class ||
                            componentType == Address.class ||
                            componentType == ProductStatus.class ||
                            componentType == OrderStatus.class ||
                            componentType == PaymentStatus.class ||
                            componentType == PaymentMethod.class ||
                            componentType == UserRole.class) {

                        return ObjectInputFilter.Status.ALLOWED;
                    }

                    System.out.println("Rejected array component: " + componentType.getName());
                    return ObjectInputFilter.Status.REJECTED;
                }

                if (serialClass.getName().equals("java.util.CollSer")) {
                    return ObjectInputFilter.Status.ALLOWED;
                }

                if (serialClass.getName().equals("java.util.ImmutableCollections$MapN")) {
                    return ObjectInputFilter.Status.ALLOWED;
                }

                if (serialClass == ApplicationData.class ||
                        serialClass == Product.class ||
                        serialClass == User.class ||
                        serialClass == Cart.class ||
                        serialClass == Category.class ||
                        serialClass == Discount.class ||
                        serialClass == Order.class ||
                        serialClass == Payment.class ||
                        serialClass == OrderItem.class ||
                        serialClass == Address.class ||

                        serialClass == ProductStatus.class ||
                        serialClass == OrderStatus.class ||
                        serialClass == PaymentStatus.class ||
                        serialClass == PaymentMethod.class ||
                        serialClass == UserRole.class ||

                        serialClass == UUID.class ||
                        serialClass == BigDecimal.class ||
                        serialClass == BigInteger.class ||
                        serialClass == String.class) {

                    return ObjectInputFilter.Status.ALLOWED;
                }

                System.out.println("Rejected class: " + serialClass.getName());
                return ObjectInputFilter.Status.REJECTED;
            });

            Object object = inputStream.readObject();

            if (!(object instanceof ApplicationData data)) {
                throw new IllegalStateException("Invalid application data file");
            }

            MapValidation<Product> productsValidation = new MapValidation<>();
            MapValidation<User> usersValidation = new MapValidation<>();
            MapValidation<Cart> cartsValidation = new MapValidation<>();
            MapValidation<Order> ordersValidation = new MapValidation<>();
            MapValidation<Payment> paymentsValidation = new MapValidation<>();
            MapValidation<Category> categoriesValidation = new MapValidation<>();
            MapValidation<Discount> discountsValidation = new MapValidation<>();

            Map<UUID, Product> products = data.getProducts();
            Map<UUID, User> users = data.getUsers();
            Map<UUID, Cart> carts = data.getCarts();
            Map<UUID, Order> orders = data.getOrders();
            Map<UUID, Payment> payments = data.getPayments();
            Map<UUID, Category> categories = data.getCategories();
            Map<UUID, Discount> discounts = data.getDiscounts();

            try {
                productsValidation.validation(products);
                usersValidation.validation(users);
                cartsValidation.validation(carts);
                ordersValidation.validation(orders);
                paymentsValidation.validation(payments);
                categoriesValidation.validation(categories);
                discountsValidation.validation(discounts);
            } catch (InvalidObjectException e) {
                throw new IllegalStateException("Failed to load application data", e);
            }

            for (Product product : products.values()) {
                Category category = product.getCategory();

                if (category == null || !categories.containsKey(category.getId())) {
                    throw new InvalidObjectException("Invalid Product-Category relationship");
                }
            }

            for (Cart cart : carts.values()) {
                User user = users.get(cart.getCustomerID());

                if (!(user instanceof Customer)) {
                    throw new InvalidObjectException("Invalid Cart-Customer relationship");
                }
            }

            for (User user : users.values()) {
                if (!(user instanceof Customer customer)) {
                    continue;
                }

                Cart cart = customer.getCart();

                if (cart == null ||
                        carts.get(cart.getId()) != cart ||
                        !Objects.equals(cart.getCustomerID(), customer.getId())) {
                    throw new InvalidObjectException(
                            "Invalid Customer-Cart relationship");
                }
            }

            for (Cart cart : carts.values()) {
                for (CartItem item : cart.getItems()) {
                    if (item == null || item.getProduct() == null ||
                            !products.containsKey(item.getProduct().getId())) {
                        throw new InvalidObjectException("Invalid CartItem-Product relationship");
                    }
                }
            }

            for (Order order : orders.values()) {
                User user = users.get(order.getCustomerID());

                if (!(user instanceof Customer)) {
                    throw new InvalidObjectException("Invalid Order-Customer relationship");
                }
            }

            for (Payment payment : payments.values()) {
                if (!orders.containsKey(payment.getOrderId())) {
                    throw new InvalidObjectException("Invalid Payment-Order relationship");
                }
            }

            return data;
        } catch (NoSuchFileException e) {
            throw e;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load application data", e);
        }
    }
}