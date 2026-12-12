package com.ecommerce.service;

import com.ecommerce.model.*;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, UserRepository userRepository) {
        Objects.requireNonNull(orderRepository, "OrderRepository must not be null");
        Objects.requireNonNull(productRepository, "ProductRepository must not be null");
        Objects.requireNonNull(userRepository, "UserRepository must not be null");
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    /* CREATE & GET ORDERS METHODS */
    public void placeOrder(UUID customerId, Address address) {
        Objects.requireNonNull(customerId, "CustomerId must not be null");
        Objects.requireNonNull(address, "Address must not be null");
        User user = userRepository
                .findByID(customerId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!(user instanceof Customer customer))
            throw new IllegalArgumentException("This user is not a customer");

        Address shippingAddress = customer
                .getAddresses()
                .stream()
                .filter(address1 -> address1.id().equals(address.id()))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("this address doesnt exist. Please add this to the user addresses"));

        Cart customerCart = validateCartForCheckout(customer);
        Map<Product, Integer> productDetail = new HashMap<>();
        List<OrderItem> orderItems = createOrderItems(customerCart, productDetail);
        Order order = new Order(customer, orderItems, shippingAddress);

        productDetail.forEach((product, quantity) -> product.decreaseStockCount(quantity));
        try {
            orderRepository.save(order);
            customerCart.clearCart();
        } catch (RuntimeException e){
            try {
                productDetail.forEach((product, quantity) -> product.increaseStockCount(quantity));
            } catch (RuntimeException ex) {
                e.addSuppressed(ex);
            }
            throw e;
        }
    }

    private List<OrderItem> createOrderItems(Cart customerCart, Map<Product, Integer> productDetail) {
        List<CartItem> cartItems = customerCart.getItems();
        List<OrderItem> orderItems = new ArrayList<>();
        cartItems.forEach(cartItem -> {
            Product product = productRepository
                    .findByID(cartItem.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
            if (product.isAvailable() && product.getStock() >= cartItem.getQuantity()){
                orderItems.add(new OrderItem(product, cartItem.getQuantity()));
                productDetail.put(product, cartItem.getQuantity());
            }
            else throw new IllegalArgumentException("Product dont have enough Stock or product has been INACTIVE");
        });
        return orderItems;
    }

    private Cart validateCartForCheckout(Customer customer) {
        Cart customerCart = customer.getCart();

        if (customerCart.getItems().isEmpty())
            throw new IllegalArgumentException("Cart is empty. Add one at least");

        return customerCart;
    }

    public BigDecimal calculateOrderTotal(UUID orderId) {
        Objects.requireNonNull(orderId, "Order Id must not be null");
        return orderRepository
                .findByID(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"))
                .getTotalAmount();
    }

    public Optional<Order> getOrderById(UUID orderId) {
        Objects.requireNonNull(orderId, "Order Id must not be null");
        return orderRepository.findByID(orderId);
    }

    public List<Order> getOrdersByCustomerId(UUID customerId) {
        Objects.requireNonNull(customerId, "Customer Id must not be null");
        return orderRepository.findByCustomerId(customerId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        Objects.requireNonNull(status, "Status must not be null");
        return orderRepository.findByStatus(status);
    }

    public List<Order> getOrdersByDateRange(LocalDateTime firstDate, LocalDateTime lastDate) {
        Objects.requireNonNull(firstDate, "firstDate must not be null");
        Objects.requireNonNull(lastDate, "lastDate must not be null");

        return orderRepository.findByDateRange(firstDate, lastDate);
    }
    /* CREATE & GET ORDERS METHODS */

    /* EDIT ORDERS METHODS */
    public void updateOrderStatus(UUID orderId) {
        Objects.requireNonNull(orderId, "Order Id must not be null");
        Order order = orderRepository
                .findByID(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.levelUpStatus();
    }

    public void cancelOrder(UUID orderId) {
        Objects.requireNonNull(orderId, "Order Id must not be null");
        Order order = orderRepository
                .findByID(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.cancel();
    }
    /* EDIT ORDERS METHODS */
}