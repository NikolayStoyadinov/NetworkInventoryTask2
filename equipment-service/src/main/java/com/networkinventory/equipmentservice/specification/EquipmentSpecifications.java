package com.networkinventory.equipmentservice.specification;

import org.springframework.data.jpa.domain.Specification;

public final class EquipmentSpecifications {

    private EquipmentSpecifications() {
    }

    // CASE-INSENSITIVE TEXT FILTER

    public static <T> Specification<T> textEquals(
            String field,
            String value
    ) {

        return (root, query, cb) -> {

            if (value == null || value.isBlank()) {
                return cb.conjunction();
            }

            return cb.equal(
                    cb.lower(root.<String>get(field)),
                    value.trim().toLowerCase(
                            java.util.Locale.ROOT
                    )
            );
        };
    }

    // NUMERIC ID FILTER

    public static <T> Specification<T> idEquals(
            String field,
            Long value
    ) {

        return (root, query, cb) -> {

            if (value == null) {
                return cb.conjunction();
            }

            return cb.equal(root.get(field), value);
        };
    }

    // PARENT ENTITY ID FILTER

    public static <T> Specification<T> parentIdEquals(
            String relationship,
            Long value
    ) {

        return (root, query, cb) -> {

            if (value == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get(relationship).get("id"),
                    value
            );
        };
    }
}