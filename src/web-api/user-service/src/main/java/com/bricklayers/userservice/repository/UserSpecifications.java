package com.bricklayers.userservice.repository;

import com.bricklayers.userservice.dto.UserSearchCriteria;
import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.model.User;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserSpecifications
  @version  1.0.0
  @since 12.12.2026
*/
public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<User> matching(UserSearchCriteria criteria) {
        List<Specification<User>> specifications = new ArrayList<>();
        if (criteria.role() != null) {
            specifications.add(hasRole(criteria.role()));
        }
        if (criteria.locked() != null) {
            specifications.add(isLocked(criteria.locked()));
        }
        if (criteria.neverSeen() != null) {
            specifications.add(neverSeen(criteria.neverSeen()));
        }
        if (criteria.query() != null && !criteria.query().isBlank()) {
            specifications.add(contains(criteria.query()));
        }
        return Specification.allOf(specifications);
    }

    public static Specification<User> hasRole(Role role) {
        return (root, query, cb) -> cb.isMember(role, root.<Set<Role>>get("roles"));
    }

    public static Specification<User> isLocked(boolean locked) {
        return (root, query, cb) -> cb.equal(root.get("locked"), locked);
    }

    public static Specification<User> neverSeen(boolean neverSeen) {
        return (root, query, cb) -> neverSeen ? cb.isNull(root.get("lastSeenAt")) : cb.isNotNull(root.get("lastSeenAt"));
    }

    public static Specification<User> contains(String text) {
        String pattern = "%" + escape(text.trim().toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("email")), pattern, '\\'),
                cb.like(cb.lower(root.get("firstName")), pattern, '\\'),
                cb.like(cb.lower(root.get("lastName")), pattern, '\\'),
                cb.like(cb.lower(cb.concat(cb.concat(root.get("firstName"), " "), root.get("lastName"))), pattern, '\\'));
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
