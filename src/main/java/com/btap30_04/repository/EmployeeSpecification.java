package com.btap30_04.repository;

import com.btap30_04.entity.Employee;
import org.springframework.data.jpa.domain.Specification;

public class EmployeeSpecification {

    public static Specification<Employee> filter(String name, Long deptId, Integer minAge, Integer maxAge) {
        return (root, query, cb) -> {

            var predicates = cb.conjunction();

            if (name != null && !name.isEmpty()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }

            if (deptId != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("department").get("id"), deptId));
            }

            if (minAge != null) {
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("age"), minAge));
            }

            if (maxAge != null) {
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("age"), maxAge));
            }

            return predicates;
        };
    }
}
