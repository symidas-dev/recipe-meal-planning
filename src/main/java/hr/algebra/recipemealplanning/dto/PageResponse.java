package hr.algebra.recipemealplanning.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Stable pagination envelope for the REST API. Spring's {@code Page} serializes its internal structure and
 * changes between versions; this record is the contract.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(
                List.copyOf(page.getContent()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
