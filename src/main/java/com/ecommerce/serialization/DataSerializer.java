package com.ecommerce.serialization;

import com.ecommerce.discount.Discount;
import com.ecommerce.exception.base.BusinessException;
import com.ecommerce.model.*;
import com.ecommerce.model.enums.*;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;
import java.util.UUID;

public class DataSerializer {

    public void save(ApplicationData data) {
        Objects.requireNonNull(data, "Data must not be null");

        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream("application-data.ser"))) {
            outputStream.writeObject(data);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save application data", e);
        }
    }

    public ApplicationData load() {
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream("application-data.ser"))) {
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

            return data;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load application data", e);
        }
    }
}
