package com.ecommerce.service;

import com.ecommerce.concurrent.CommerceLock;
import com.ecommerce.exception.cart.CartItemNotFoundException;
import com.ecommerce.exception.cart.CartNotFoundException;
import com.ecommerce.exception.product.InsufficientStockException;
import com.ecommerce.exception.product.ProductNotFoundException;
import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CommerceLock lock = CommerceLock.getInstance();

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        Objects.requireNonNull(cartRepository, "CartRepository must not be null");
        Objects.requireNonNull(productRepository, "ProductRepository must not be null");
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    /* CREATE & GET PRODUCTS METHODS */
    public List<Cart> getCartByCustomerId(UUID customerId) {
        Objects.requireNonNull(customerId, "CustomerId must not be null");
        return cartRepository.findByCustomerId(customerId);
    }

    public BigDecimal getCartTotal(UUID cartId) {
        Objects.requireNonNull(cartId, "CartId must not be null");
        Cart cart = this.getCart(cartId);
        return cart.getTotalAmount();
    }

    public int getCartItemCount(UUID cartId) {
        Objects.requireNonNull(cartId, "CartId must not be null");
        Cart cart = this.getCart(cartId);
        return cart.getItemCount();
    }

    public void addItemToCart(UUID cartId, CartItem cartItem) {
        synchronized (lock) {
            Objects.requireNonNull(cartId, "CartId must not be null");
            Objects.requireNonNull(cartItem, "CartItem must not be null");

            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ProductNotFoundException("Product Not found"));

            Cart cart = this.getCart(cartId);

            Optional<CartItem> existedCartItem = cart
                    .getItems()
                    .stream()
                    .filter(cartItem1 -> cartItem1.getProduct().getId().equals(product.getId()))
                    .findFirst();

            int subtotalQuantity = cartItem.getQuantity();

            if (existedCartItem.isPresent())
                subtotalQuantity = Math.addExact(subtotalQuantity, existedCartItem.get().getQuantity());

            CartItem newCartItem = new CartItem(product, cartItem.getQuantity());

            if (product.isAvailable() && product.getStock() >= subtotalQuantity)
                cart.addToCart(newCartItem);
            else throw new InsufficientStockException("Insufficient stock");
        }
    }

    public void removeItemFromCart(UUID cartId, CartItem cartItem) {
        synchronized (lock) {
            Objects.requireNonNull(cartId, "CartId must not be null");
            Objects.requireNonNull(cartItem, "CartItem must not be null");
            Cart cart = this.getCart(cartId);
            cart.removeFromCart(cartItem);
        }
    }
    /* CREATE & GET PRODUCTS METHODS */

    /* EDIT PRODUCTS METHODS */
    public void updateItemQuantity(UUID cartId, UUID cartItemId, int count) {
        synchronized (lock) {
            Objects.requireNonNull(cartId, "CartId must not be null");
            Objects.requireNonNull(cartItemId, "CartItemId must not be null");

            if (count <= 0)
                throw new IllegalArgumentException("count must be greater than ZERO");

            Cart cart = this.getCart(cartId);

            CartItem cartItem = cart
                    .getItems()
                    .stream()
                    .filter(cartItem1 -> cartItem1.getId().equals(cartItemId))
                    .findFirst()
                    .orElseThrow(() -> new CartItemNotFoundException("CartItem Not found"));

            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ProductNotFoundException("Product Not found"));

            if (count <= product.getStock() && product.isAvailable())
                cartItem.updateQuantity(count);
            else throw new InsufficientStockException("Insufficient stock");
        }
    }

    public void increaseItemQuantity(UUID cartId, UUID cartItemId, int count) {
        synchronized (lock) {
            Objects.requireNonNull(cartId, "CartId must not be null");
            Objects.requireNonNull(cartItemId, "CartItemId must not be null");

            if (count <= 0)
                throw new IllegalArgumentException("count must be greater than ZERO");

            Cart cart = this.getCart(cartId);

            CartItem cartItem = cart
                    .getItems()
                    .stream()
                    .filter(cartItem1 -> cartItem1.getId().equals(cartItemId))
                    .findFirst()
                    .orElseThrow(() -> new CartItemNotFoundException("CartItem Not found"));

            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ProductNotFoundException("Product Not found"));

            if (Math.addExact(cartItem.getQuantity(), count) <= product.getStock() && product.isAvailable())
                cartItem.increaseQuantity(count);
            else throw new InsufficientStockException("Insufficient stock");
        }
    }

    public void decreaseItemQuantity(UUID cartId, UUID cartItemId, int count) {
        synchronized (lock) {
            Objects.requireNonNull(cartId, "CartId must not be null");
            Objects.requireNonNull(cartItemId, "CartItemId must not be null");

            if (count <= 0)
                throw new IllegalArgumentException("count must be greater than ZERO");

            Cart cart = this.getCart(cartId);
            CartItem cartItem = this.getCartItem(cartItemId, cart);
            cart.decreaseItemQuantity(cartItem, count);
        }
    }

    public void clearCart(UUID cartId) {
        synchronized (lock) {
            Objects.requireNonNull(cartId, "CartId must not be null");
            Cart cart = this.getCart(cartId);
            cart.clearCart();
        }
    }
    /* EDIT PRODUCTS METHODS */

    /* STATE MANAGEMENT METHODS */
    public boolean isCartEmpty(UUID cartId) {
        Objects.requireNonNull(cartId, "CartId must not be null");
        Cart cart = this.getCart(cartId);
        return cart.isEmpty();
    }
    /* STATE MANAGEMENT METHODS */

    private Cart getCart(UUID cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new CartNotFoundException("Cart Not Found"));
    }

    private CartItem getCartItem(UUID cartItemId, Cart cart) {
        return cart
                .getItems()
                .stream()
                .filter(cartItem1 -> cartItem1.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException("CartItem Not found"));
    }
}
