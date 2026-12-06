package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.ListingEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ListingSpecifications {

    private ListingSpecifications() {
    }

    public static Specification<ListingEntity> filterListings(Long companyId, String filterBy, String filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("companyId"), companyId));
            if (filterBy != null && !filterBy.isBlank() && filter != null && !filter.isBlank()) {
                String val = filter.trim().toLowerCase();
                switch (filterBy.trim().toLowerCase()) {
                    case "id" -> {
                        try {
                            predicates.add(cb.equal(root.get("id"), Long.parseLong(val)));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    case "sku" -> predicates.add(cb.like(cb.lower(root.get("sku")), "%" + val + "%"));
                    case "channel_id" -> {
                        try {
                            predicates.add(cb.equal(root.get("channelId"), Long.parseLong(val)));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    default -> {
                    }
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
