package com.jobportal.specification;

import com.jobportal.entity.Job;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


public class JobSpecification {
    public static Specification<Job> filterJobs(String keyword, String location, BigDecimal minSalary, BigDecimal maxSalary) {
           return (root,query,criteriaBuilder)-> {
               List<Predicate> predicates = new ArrayList<>();

               if (keyword != null && !keyword.isEmpty()) {
                   String search = "%" + keyword.toLowerCase() + "%";
                   predicates.add(criteriaBuilder.or(
                           criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), search),
                           criteriaBuilder.like(criteriaBuilder.lower(root.get("company")), search)));
               }
               if (location != null && !location.isBlank()) {
                   predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("location")),
                           "%" + location.toLowerCase() + "%"));
               }

               if (minSalary != null) {
                   predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("salary"), minSalary));
               }

               if (maxSalary != null) {
                   predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("salary"), maxSalary));
               }

               return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
           };
    }
}
