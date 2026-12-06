package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.WalletStatementEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class WalletStatementSpecifications {

    private WalletStatementSpecifications() {
    }

    public static Specification<WalletStatementEntity> filterStatements(Long companyId, String fromStr, String toStr) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("companyId"), companyId));
            if (fromStr != null && !fromStr.isBlank()) {
                try {
                    LocalDate from = LocalDate.parse(fromStr.trim().substring(0, 10));
                    predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from.atStartOfDay()));
                } catch (Exception ignored) {
                }
            }
            if (toStr != null && !toStr.isBlank()) {
                try {
                    LocalDate to = LocalDate.parse(toStr.trim().substring(0, 10));
                    predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to.atTime(23, 59, 59)));
                } catch (Exception ignored) {
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
