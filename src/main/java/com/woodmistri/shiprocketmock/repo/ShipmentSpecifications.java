package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.ShipmentEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ShipmentSpecifications {

    private ShipmentSpecifications() {
    }

    public static Specification<ShipmentEntity> filterShipments(
            Long companyId,
            String status,
            String awb,
            Long orderId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("companyId"), companyId));
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("status")), status.trim().toLowerCase()));
            }
            if (awb != null && !awb.isBlank()) {
                predicates.add(cb.equal(root.get("awbCode"), awb.trim()));
            }
            if (orderId != null) {
                predicates.add(cb.equal(root.get("order").get("id"), orderId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
