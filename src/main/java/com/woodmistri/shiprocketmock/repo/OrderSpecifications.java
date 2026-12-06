package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.OrderEntity;
import com.woodmistri.shiprocketmock.entities.ShipmentEntity;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<OrderEntity> filterOrders(
            Long companyId,
            Boolean returnOrdersOnly,
            String filterBy,
            String filterValue,
            String search,
            String pickupLocation,
            Long channelId,
            Integer fbs,
            Integer fbsAllOrders,
            String fromDate,
            String toDate,
            String updatedFrom,
            String updatedTo) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("companyId"), companyId));

            if (Boolean.TRUE.equals(returnOrdersOnly)) {
                predicates.add(cb.isTrue(root.get("returnOrder")));
            }
            if (pickupLocation != null && !pickupLocation.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("pickupLocation")), "%" + pickupLocation.trim().toLowerCase() + "%"));
            }
            if (channelId != null) {
                predicates.add(cb.equal(root.get("channelId"), channelId));
            }
            if (fbs != null && (fbsAllOrders == null || fbsAllOrders == 0)) {
                predicates.add(cb.equal(root.get("isFbs"), fbs));
            }
            if (filterBy != null && !filterBy.isBlank() && filterValue != null && !filterValue.isBlank()) {
                String val = filterValue.trim().toLowerCase();
                switch (filterBy.trim().toLowerCase()) {
                    case "status" -> predicates.add(cb.equal(cb.lower(root.get("status")), val));
                    case "payment_method" -> predicates.add(cb.equal(cb.lower(root.get("paymentMethod")), val));
                    case "delivery_country" -> predicates.add(cb.equal(cb.lower(root.get("shippingCountry")), val));
                    case "channel_order_id" -> predicates.add(cb.equal(cb.lower(root.get("channelOrderId")), val));
                    default -> {
                    }
                }
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Join<OrderEntity, ShipmentEntity> shipmentJoin = root.join("shipments", JoinType.LEFT);
                query.distinct(true);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("channelOrderId")), pattern),
                        cb.like(cb.lower(shipmentJoin.get("awbCode")), pattern),
                        cb.like(cb.lower(root.get("billingCustomerName")), pattern)
                ));
            }
            addDateRange(predicates, cb, root.get("createdAt"), fromDate, toDate);
            addDateRange(predicates, cb, root.get("updatedAt"), updatedFrom, updatedTo);

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void addDateRange(
            List<Predicate> predicates,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            jakarta.persistence.criteria.Path<LocalDateTime> path,
            String fromStr,
            String toStr) {
        if (fromStr != null && !fromStr.isBlank()) {
            try {
                LocalDate from = LocalDate.parse(fromStr.trim().substring(0, 10));
                predicates.add(cb.greaterThanOrEqualTo(path, from.atStartOfDay()));
            } catch (Exception ignored) {
            }
        }
        if (toStr != null && !toStr.isBlank()) {
            try {
                LocalDate to = LocalDate.parse(toStr.trim().substring(0, 10));
                predicates.add(cb.lessThanOrEqualTo(path, to.atTime(23, 59, 59)));
            } catch (Exception ignored) {
            }
        }
    }
}
