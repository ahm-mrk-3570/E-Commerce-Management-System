package com.ecommerce.util;

import java.io.InvalidObjectException;
import java.util.Map;
import java.util.UUID;

public class MapValidation<T extends Identifiable> {
    public void validation(Map<UUID, T> data) throws InvalidObjectException {
        if (data == null)
            throw new InvalidObjectException("Data is broken");

        for (var d : data.values()){
            if (d == null)
                throw new InvalidObjectException("Data is broken");
        }

        for (var id : data.keySet()){
            if (id == null)
                throw new InvalidObjectException("Data is broken");
        }

        for (Map.Entry<UUID, T> entry : data.entrySet()) {
            UUID uuid = entry.getKey();
            T t = entry.getValue();
            if (!uuid.equals(t.getId()))
                throw new InvalidObjectException("Data is broken");
        }
    }
}
