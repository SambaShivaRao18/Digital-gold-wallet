package com.dgw.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PaginationUtil {

    private static final Set<Integer> ALLOWED_PAGE_SIZES =
            Set.of(5, 10, 20, 50);

    private PaginationUtil() {
    }

    // Existing method - preserves user pagination behavior
    public static Pageable createPageable(
            int page,
            int size,
            String sortField
    ) {

        int safePage = Math.max(page, 0);

        int safeSize = ALLOWED_PAGE_SIZES.contains(size)
                ? size
                : 10;

        String safeSortField =
                Set.of("userId", "name", "email", "createdAt")
                        .contains(sortField)
                        ? sortField
                        : "userId";

        return PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Direction.DESC, safeSortField)
        );
    }

    // Overloaded method for other modules
    public static Pageable createPageable(
            int page,
            int size,
            String sortField,
            Set<String> allowedSortFields,
            Sort.Direction direction
    ) {

        int safePage = Math.max(page, 0);

        int safeSize = ALLOWED_PAGE_SIZES.contains(size)
                ? size
                : 10;

        String safeSortField =
                allowedSortFields.contains(sortField)
                        ? sortField
                        : allowedSortFields.iterator().next();

        return PageRequest.of(
                safePage,
                safeSize,
                Sort.by(direction, safeSortField)
        );
    }
}