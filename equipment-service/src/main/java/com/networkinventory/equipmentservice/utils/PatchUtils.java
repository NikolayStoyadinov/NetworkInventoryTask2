package com.networkinventory.equipmentservice.util;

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

    public static Long getLong(
            Map<String, Object> patch,
            String field,
            Long currentValue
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
                    field + " must be an integer"
            );
        }

        try {
            return new BigDecimal(
                    number.toString()
            ).longValueExact();

        } catch (ArithmeticException | NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    field + " must be a valid long integer"
            );
        }
    }

    public static Integer getInteger(
            Map<String, Object> patch,
            String field,
            Integer currentValue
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
                    field + " must be an integer"
            );
        }

        try {
            return new BigDecimal(
                    number.toString()
            ).intValueExact();

        } catch (ArithmeticException | NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    field + " must be a valid integer"
            );
        }
    }
}