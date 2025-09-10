package com.example.course_management.entRepo;

import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;


@AllArgsConstructor
public class CourseSpecification implements Specification<CourseEntity> {

    private Timestamp  createdAtStart;
    private Timestamp  createdAtEnd;

    @Override
    public Predicate toPredicate(Root<CourseEntity> root, CriteriaQuery<?> query, CriteriaBuilder cb ) {

        List<Predicate> predicates = new ArrayList<>();


        if(createdAtStart != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdAtStart));
        }
        if (createdAtEnd != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), createdAtEnd));
        }
        return cb.and(predicates.toArray(new Predicate[0]));
    }

}
