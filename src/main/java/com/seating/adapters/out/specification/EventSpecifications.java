package com.seating.adapters.out.specification;


import com.seating.adapters.out.persistence.entity.event.Event;
import com.seating.adapters.out.persistence.entity.event.EventStatus;
import com.seating.adapters.out.persistence.entity.place.Place;
import com.seating.ports.in.query.EventFilterQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

@UtilityClass
public class EventSpecifications {

    public static Specification<Event> hasStatus(String status) {
        return (root, query, cb) -> {
            if (status == null || status.isBlank()) return cb.conjunction();
            Join<Event, EventStatus> statusJoin = root.join("status", JoinType.INNER);
            return cb.equal(cb.lower(statusJoin.get("name")), status.toLowerCase());
        };
    }

    public static Specification<Event> hasCity(String city) {
        return (root, query, cb) -> {
            if (city == null || city.isBlank()) return cb.conjunction();
            Join<Event, Place> placeJoin = root.join("place", JoinType.INNER);
            return cb.equal(cb.lower(placeJoin.get("city")), city.toLowerCase());
        };
    }

    public static Specification<Event> beginDateFrom(Instant fromDate) {
        return (root, query, cb) -> {
            if (fromDate == null) return cb.conjunction();
            return cb.greaterThanOrEqualTo(root.get("beginDate"), fromDate);
        };
    }

    public static Specification<Event> hasNameLike(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) return cb.conjunction();
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    public static Specification<Event> buildFilter(EventFilterQuery filter) {
        return Specification
                .where(hasStatus(filter.getStatus()))
                .and(hasCity(filter.getCity()))
                .and(beginDateFrom(filter.getFromDate()))
                .and(hasNameLike(filter.getName()));
    }
}
