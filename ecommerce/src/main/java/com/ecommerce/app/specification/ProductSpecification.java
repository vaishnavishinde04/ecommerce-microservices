package com.ecommerce.app.specification;

import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.app.entity.Product;
import com.ecommerce.app.entity.ProductStatus;

public class ProductSpecification {

    public static Specification<Product> hasName(String name) {

        return (root, query, cb) -> {

            if (name == null || name.isBlank()) {
                return null;
            }

            return cb.like(
                    cb.lower(root.get("name")),
                    "%" + name.toLowerCase() + "%"
            );
        };
    }

    public static Specification<Product> hasMinPrice(Double minPrice) {

        return (root, query, cb) -> {

            if (minPrice == null) {
                return null;
            }

            return cb.greaterThanOrEqualTo(
                    root.get("price"),
                    minPrice
            );
        };
    }

    public static Specification<Product> hasMaxPrice(Double maxPrice) {

        return (root, query, cb) -> {

            if (maxPrice == null) {
                return null;
            }

            return cb.lessThanOrEqualTo(
                    root.get("price"),
                    maxPrice
            );
        };
    }

    public static Specification<Product> hasStatus(ProductStatus status) {

        return (root, query, cb) -> {

            if (status == null) {
                return null;
            }

            return cb.equal(
                    root.get("status"),
                    status
            );
        };
    }

    public static Specification<Product> isInStock() {

        return (root, query, cb) ->
                cb.greaterThan(root.get("stock"), 0);
    }
    
    public static Specification<Product> hasCategory(Long categoryId) {

        return (root, query, cb) -> {

            if (categoryId == null) {
                return null;
            }

            return cb.equal(
                root.join("categories").get("id"),
                categoryId
            );
        };
    }
}