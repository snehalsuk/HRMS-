package com.hrms.service;

import com.hrms.entity.Employee;
import com.hrms.entity.EmploymentStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    public static Specification<Employee> withFilters(
            String search, Long departmentId, EmploymentStatus status, String designation, LocalDate joinedAfter, LocalDate joinedBefore) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String like = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("firstName")), like),
                        cb.like(cb.lower(root.get("lastName")), like),
                        cb.like(cb.lower(root.get("employeeCode")), like)
                ));
            }
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("employmentStatus"), status));
            }
            if (designation != null && !designation.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("designation")), "%" + designation.toLowerCase() + "%"));
            }
            if (joinedAfter != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("joiningDate"), joinedAfter));
            }
            if (joinedBefore != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("joiningDate"), joinedBefore));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
