package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.ProductEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<ProductEntity> filterProducts(Long companyId, String filterBy, String filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("companyId"), companyId));
            if (filterBy != null && !filterBy.isBlank() && filter != null && !filter.isBlank()) {
                String val = "%" + filter.trim().toLowerCase() + "%";
                switch (filterBy.trim().toLowerCase()) {
                    case "sku" -> predicates.add(cb.like(cb.lower(root.get("sku")), val));
                    case "name" -> predicates.add(cb.like(cb.lower(root.get("name")), val));
                    case "status" -> predicates.add(cb.equal(cb.lower(root.get("status")), filter.trim().toLowerCase()));
                    default -> {
                    }
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
