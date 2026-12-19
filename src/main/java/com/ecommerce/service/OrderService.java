package com.ecommerce.service;

import com.ecommerce.concurrent.CommerceLock;
import com.ecommerce.exception.base.BusinessException;
import com.ecommerce.exception.base.ResourceNotFoundException;
import com.ecommerce.exception.discount.DiscountNotFoundException;
import com.ecommerce.exception.order.OrderNotFoundException;
import com.ecommerce.exception.product.ProductNotFoundException;
import com.ecommerce.exception.product.ProductUnavailableException;
import com.ecommerce.exception.user.UserIsNotCustomerException;
import com.ecommerce.exception.user.UserNotFoundException;
import com.ecommerce.model.*;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.discount.Discount;
import com.ecommerce.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final DiscountService discountService;
    private final CommerceLock lock = CommerceLock.getInstance();

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, UserRepository userRepository, DiscountService discountService) {
        Objects.requireNonNull(orderRepository, "OrderRepository must not be null");
        Objects.requireNonNull(productRepository, "ProductRepository must not be null");
        Objects.requireNonNull(userRepository, "UserRepository must not be null");
        Objects.requireNonNull(discountService, "DiscountService must not be null");
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.discountService = discountService;
    }

    /* CREATE & GET ORDERS METHODS */
    private Customer userExist(UUID customerId) {
        User user = userRepository
                .findById(customerId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!(user instanceof Customer customer))
            throw new UserIsNotCustomerException("This user is not a customer");

        return customer;
    }

    private Address addressExists(Address address, Customer customer) {
        return customer
                .getAddresses()
                .stream()
                .filter(address1 -> address1.id().equals(address.id()))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException("this address doesnt exist. Please add this to the user addresses"));
    }

    private void restoreCart(Cart customerCart, List<CartItem> cartItemsSnapshot, RuntimeException ex) {
        try {
            customerCart.returnCartItems(cartItemsSnapshot);
        } catch (RuntimeException e) {
            ex.addSuppressed(e);
        }
    }

    private void restoreProducts(Map<Product, Integer> updatedProducts, RuntimeException ex) {
        updatedProducts.forEach((product, quantity) -> {
            try {
                product.increaseStockCount(quantity);
            } catch (RuntimeException e) {
                ex.addSuppressed(e);
            }
        });
    }

    private void rollBackDiscount(RuntimeException ex, boolean discountApplied, Discount discount) {
        if (discountApplied) {
            try {
                discount.decreaseUsageCount();
            } catch (RuntimeException e) {
                ex.addSuppressed(e);
            }
        }
    }

    private void rollBackOrder(RuntimeException ex, boolean orderSaved, Cart customerCart, List<CartItem> cartItemsSnapshot, Order order) {
        if (orderSaved) {
            restoreCart(customerCart, cartItemsSnapshot, ex);

            try {
                orderRepository.deleteById(order.getId());
            } catch (RuntimeException e){
                ex.addSuppressed(e);
            }
        }
    }

    private List<OrderItem> createOrderItems(Cart customerCart, Map<Product, Integer> productDetail) {
        List<CartItem> cartItems = customerCart.getItems();
        List<OrderItem> orderItems = new ArrayList<>();
        cartItems.forEach(cartItem -> {
            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ProductNotFoundException("Product not found"));
            if (product.isAvailable() && product.getStock() >= cartItem.getQuantity()){
                orderItems.add(new OrderItem(product, cartItem.getQuantity()));
                productDetail.put(product, cartItem.getQuantity());
            }
            else throw new ProductUnavailableException("Product dont have enough Stock or product has been INACTIVE");
        });
        return orderItems;
    }

    private Cart validateCartForCheckout(Customer customer) {
        Cart customerCart = customer.getCart();

        if (customerCart.getItems().isEmpty())
            throw new BusinessException("Cart is empty. Add one at least");

        return customerCart;
    }

    private Order checkout(Customer customer, Address shippingAddress, Discount discount) {
        Cart customerCart = validateCartForCheckout(customer);
        Map<Product, Integer> productDetail = new HashMap<>();
        Map<Product, Integer> updatedProducts = new HashMap<>();
        List<OrderItem> orderItems = createOrderItems(customerCart, productDetail);
        List<CartItem> cartItemsSnapshot = new ArrayList<>(customer.getCart().getItems());

        BigDecimal totalAmount = orderItems
                .stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        boolean orderSaved = false;

        Order order = null;
        boolean discountApplied = false;

        try {
            if (discount != null) {
                BigDecimal totalAmountAfterDiscount = discount.useDiscount(totalAmount);
                discountApplied = true;
                BigDecimal discountAmount = totalAmount.subtract(totalAmountAfterDiscount);

                order = new Order(customer, orderItems, shippingAddress, discount, discountAmount);
            }
            else {
                order = new Order(customer, orderItems, shippingAddress, null, null);
            }

            productDetail.forEach((product, quantity) -> {
                product.decreaseStockCount(quantity);
                updatedProducts.put(product, quantity);
            });

            orderRepository.save(order);
            orderSaved = true;
            customerCart.clearCart();
        } catch (RuntimeException ex) {
            rollBackOrder(ex, orderSaved, customerCart, cartItemsSnapshot, order);
            rollBackDiscount(ex, discountApplied, discount);
            restoreProducts(updatedProducts, ex);
            throw ex;
        }

        return order;
    }

    public Order placeOrder(UUID customerId, Address address, UUID discountId) {
        synchronized (lock) {
            Objects.requireNonNull(customerId, "CustomerId must not be null");
            Objects.requireNonNull(address, "Address must not be null");

            Customer customer = userExist(customerId);
            Address shippingAddress = addressExists(address, customer);

            Discount discount = null;

            if (discountId != null)
                discount = discountService.getDiscountById(discountId)
                        .orElseThrow(() -> new DiscountNotFoundException("Discount not found"));

            return checkout(customer, shippingAddress, discount);
        }
    }

    public BigDecimal calculateOrderTotal(UUID orderId) {
        Objects.requireNonNull(orderId, "Order Id must not be null");
        return orderRepository
                .findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"))
                .getTotalAmount();
    }

    public Optional<Order> getOrderById(UUID orderId) {
        Objects.requireNonNull(orderId, "Order Id must not be null");
        return orderRepository.findById(orderId);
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
        synchronized (lock) {
            Objects.requireNonNull(orderId, "Order Id must not be null");
            Order order = orderRepository
                    .findById(orderId)
                    .orElseThrow(() -> new OrderNotFoundException("Order not found"));

            order.advanceStatus();
        }
    }

    public void cancelOrder(UUID orderId) {
        synchronized (lock) {
            Objects.requireNonNull(orderId, "Order Id must not be null");
            Order order = orderRepository
                    .findById(orderId)
                    .orElseThrow(() -> new OrderNotFoundException("Order not found"));

            order.cancel();
        }
    }
    /* EDIT ORDERS METHODS */
}