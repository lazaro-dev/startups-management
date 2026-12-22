package br.com.startups.backend.common.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/** Página de resultados no formato esperado pelo {@code ui-table} do frontend (página inicia em 1). */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalItems,
        int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
