package com.ecommerce.serialization;

import com.ecommerce.concurrent.CommerceLock;
import com.ecommerce.discount.Discount;
import com.ecommerce.model.*;
import com.ecommerce.repository.*;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.*;

public class DataPersistenceManager {
    private final CommerceLock lock = CommerceLock.getInstance();
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CategoryRepository categoryRepository;
    private final DiscountRepository discountRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final DataSerializer dataSerializer;

    public DataPersistenceManager(ProductRepository productRepository, UserRepository userRepository,
                                  CartRepository cartRepository, CategoryRepository categoryRepository,
                                  DiscountRepository discountRepository, OrderRepository orderRepository,
                                  PaymentRepository paymentRepository, Path path) {
        Objects.requireNonNull(productRepository, "ProductRepository must not be null");
        Objects.requireNonNull(userRepository, "UserRepository must not be null");
        Objects.requireNonNull(cartRepository, "CartRepository must not be null");
        Objects.requireNonNull(categoryRepository, "CategoryRepository must not be null");
        Objects.requireNonNull(discountRepository, "DiscountRepository must not be null");
        Objects.requireNonNull(orderRepository, "OrderRepository must not be null");
        Objects.requireNonNull(paymentRepository, "PaymentRepository must not be null");
        Objects.requireNonNull(path, "Path must not be null");

        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.categoryRepository = categoryRepository;
        this.discountRepository = discountRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.dataSerializer = new DataSerializer(path);
    }

    public void save() {
        synchronized (lock) {
            ApplicationData data = new ApplicationData(productRepository, userRepository, cartRepository,
                    categoryRepository, discountRepository, orderRepository, paymentRepository);
            dataSerializer.save(data);
        }
    }

    public void load() throws IOException {
        synchronized (lock) {
            Map<UUID, Product> products = productRepository.getDataSnapshot();
            Map<UUID, User> users = userRepository.getDataSnapshot();
            Map<UUID, Cart> carts = cartRepository.getDataSnapshot();
            Map<UUID, Category> categories = categoryRepository.getDataSnapshot();
            Map<UUID, Discount> discounts = discountRepository.getDataSnapshot();
            Map<UUID, Order> orders = orderRepository.getDataSnapshot();
            Map<UUID, Payment> payments = paymentRepository.getDataSnapshot();

            try {
                ApplicationData data = dataSerializer.load();
                productRepository.restoreData(data.getProducts());
                userRepository.restoreData(data.getUsers());
                cartRepository.restoreData(data.getCarts());
                categoryRepository.restoreData(data.getCategories());
                discountRepository.restoreData(data.getDiscounts());
                orderRepository.restoreData(data.getOrders());
                paymentRepository.restoreData(data.getPayments());
            } catch (NoSuchFileException ex) {
                // First run: keep current repositories unchanged
            } catch (RuntimeException e) {
                try {
                    productRepository.restoreData(products);
                    userRepository.restoreData(users);
                    cartRepository.restoreData(carts);
                    categoryRepository.restoreData(categories);
                    discountRepository.restoreData(discounts);
                    orderRepository.restoreData(orders);
                    paymentRepository.restoreData(payments);
                } catch (RuntimeException ex) {
                    e.addSuppressed(ex);
                }

                throw e;
            }
        }
    }
}
