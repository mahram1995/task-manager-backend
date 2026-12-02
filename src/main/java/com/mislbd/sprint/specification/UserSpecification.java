package com.mislbd.sprint.specification;
import com.mislbd.sprint.entity.UserEntity;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class UserSpecification {

    private UserSpecification() {
    }

    public static Specification<UserEntity> search(
            String userName,
            String mobileNumber,
            String email) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (userName != null && !userName.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("userName")),
                                "%" + userName.trim().toLowerCase() + "%"
                        )
                );
            }

            if (mobileNumber != null && !mobileNumber.isBlank()) {
                predicates.add(
                        cb.like(
                                root.get("mobileNo"),
                                "%" + mobileNumber.trim() + "%"
                        )
                );
            }

            if (email != null && !email.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("email")),
                                "%" + email.trim().toLowerCase() + "%"
                        )
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

