package com.ecommerce.config;

import com.ecommerce.exception.base.InvalidConfigurationException;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppConfigValidator {
    private final AppConfig appConfig;

    public AppConfigValidator(AppConfig appConfig) {
        Objects.requireNonNull(appConfig, "AppConfig must not be null");
        this.appConfig = appConfig;
    }

    public void validateAppName(String str) {
        String appName = appConfig.getString(str);
        if (appName.isBlank())
            throw new InvalidConfigurationException("App name must not be empty");
    }

    public void validateAppVersion(String str) {
        String appVersion = appConfig.getString(str);
        if (appVersion.isBlank())
            throw new InvalidConfigurationException("App version must not be empty");

        Pattern pattern = Pattern.compile("^[0-9]+\\.[0-9]+\\.[0-9]+$");
        Matcher matcher = pattern.matcher(appVersion);

        if (!(matcher.matches()))
            throw new InvalidConfigurationException("version format is wrong");
    }

    public void validateCartMaxItems(String str) {
        int cartMaxItems;

        try {
            cartMaxItems = appConfig.getInt(str);
        } catch (NumberFormatException e) {
            throw new InvalidConfigurationException("Invalid configuration value for: " + str, e);
        }

        if (cartMaxItems <= 0)
            throw new InvalidConfigurationException("cart max items must be greater than ZERO");
    }

    public void validateOrderMinAmount(String str) {
        BigDecimal orderMinAmount;

        try {
            orderMinAmount = appConfig.getBigDecimal(str);
        } catch (NumberFormatException e) {
            throw new InvalidConfigurationException("Invalid configuration value for: " + str, e);
        }

        if (orderMinAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new InvalidConfigurationException("Order minimum amount must be greater or Equal to ZERO");
    }

    public void validatePaymentCurrency(String str) {
        String paymentCurrency = appConfig.getString(str);
        if (paymentCurrency.isBlank())
            throw new InvalidConfigurationException("Payment currency must not be empty");

        if (paymentCurrency.length() != 3)
            throw new InvalidConfigurationException("Payment currency must be 3 characters");

        Pattern pattern = Pattern.compile("^[A-Z]{3}$");
        Matcher matcher = pattern.matcher(paymentCurrency);

        if (!(matcher.matches()))
            throw new InvalidConfigurationException("Payment Currency must be in English");
    }

    public void validateAll() {
        validateAppName("app.name");
        validateAppVersion("app.version");
        validateCartMaxItems("cart.max-items");
        validateOrderMinAmount("order.min-amount");
        validatePaymentCurrency("payment.currency");
    }
}
