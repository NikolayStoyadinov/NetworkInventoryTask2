package com.networkinventory.sitesservice.util;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

public final class PatchUtils {

    private PatchUtils() {
    }

    public static void validateFields(
            Map<String, Object> patch,
            Set<String> allowedFields
    ) {

        for (String field : patch.keySet()) {

            if (!allowedFields.contains(field)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Field cannot be updated: " + field
                );
            }
        }
    }

    public static String getString(
            Map<String, Object> patch,
            String field,
            String currentValue
    ) {

        if (!patch.containsKey(field)) {
            return currentValue;
        }

        Object value = patch.get(field);

        if (value == null) {
            return null;
        }

        if (!(value instanceof String text)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    field + " must be a string"
            );
        }

        return text;
    }

    public static BigDecimal getBigDecimal(
            Map<String, Object> patch,
            String field,
            BigDecimal currentValue
    ) {

        if (!patch.containsKey(field)) {
            return currentValue;
        }

        Object value = patch.get(field);

        if (value == null) {
            return null;
        }

        if (!(value instanceof Number number)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    field + " must be a number"
            );
        }

        try {
            return new BigDecimal(number.toString());
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    field + " must be a valid decimal number"
            );
        }
    }
}