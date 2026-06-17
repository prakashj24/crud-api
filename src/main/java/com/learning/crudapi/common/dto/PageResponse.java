package com.learning.crudapi.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * A clean, API-friendly wrapper around Spring Data's {@link Page}. We expose this
 * instead of returning {@code Page} directly because {@code Page}'s JSON shape is
 * unstable across versions and leaks internal fields.
 */
@Schema(description = "Paginated collection of results")
public record PageResponse<T>(
        List<T> content,
        @Schema(example = "0") int page,
        @Schema(example = "20") int size,
        @Schema(example = "137") long totalElements,
        @Schema(example = "7") int totalPages,
        @Schema(example = "false") boolean first,
        @Schema(example = "false") boolean last
) {

    /** Build a response from a raw entity page, mapping each element to a DTO. */
    public static <E, D> PageResponse<D> from(Page<E> page, Function<E, D> mapper) {
        List<D> content = page.getContent().stream().map(mapper).toList();
        return of(content, page);
    }

    /**
     * Build a response from already-mapped content plus the pagination metadata
     * of another page. Used by the two-step (ID-page, then fetch) pattern where
     * the content is assembled separately from the page that carries the totals.
     */
    public static <T> PageResponse<T> of(List<T> content, Page<?> meta) {
        return new PageResponse<>(
                content,
                meta.getNumber(),
                meta.getSize(),
                meta.getTotalElements(),
                meta.getTotalPages(),
                meta.isFirst(),
                meta.isLast());
    }
}
