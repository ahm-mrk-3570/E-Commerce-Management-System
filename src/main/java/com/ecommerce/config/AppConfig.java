package com.ecommerce.config;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Properties;

public class AppConfig {
    private final Properties properties = new Properties();

    public AppConfig(String path) {
        Objects.requireNonNull(path, "Path must not be null");
        try(InputStream inputStream = AppConfig.class.getClassLoader().getResourceAsStream(path)) {
            if (inputStream == null)
                throw new IllegalStateException("Configuration file not found: " + path);
            properties.load(inputStream);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration: " + path, e);
        }
    }

    private String getRequiredProperty(String str) {
        Objects.requireNonNull(str, "Property must not be null");
        String s = properties.getProperty(str);
        if (s == null) throw new IllegalStateException("Property not found");
        return s;
    }

    public String getString(String str) {
        Objects.requireNonNull(str, "Property must not be null");
        return getRequiredProperty(str);
    }

    public int getInt(String str) {
        Objects.requireNonNull(str, "Property must not be null");
        return Integer.parseInt(getRequiredProperty(str));
    }

    public boolean getBoolean(String str) {
        Objects.requireNonNull(str, "Property must not be null");
        String s = getRequiredProperty(str);
        if (s.equalsIgnoreCase("false") || s.equalsIgnoreCase("true")) {
            return Boolean.parseBoolean(s);
        } else throw new IllegalStateException("Property is broken");
    }

    public BigDecimal getBigDecimal(String str) {
        Objects.requireNonNull(str, "Property must not be null");
        return new BigDecimal(getRequiredProperty(str));
    }
}
