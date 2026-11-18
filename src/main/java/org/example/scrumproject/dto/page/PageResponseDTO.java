package org.example.scrumproject.dto.page;

import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

@Data
public class PageResponseDTO<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    /** Builds a response from a Spring Data page, mapping each element with {@code mapper}. */
    public static <E, T> PageResponseDTO<T> from(Page<E> page, Function<? super E, ? extends T> mapper) {
        PageResponseDTO<T> response = new PageResponseDTO<>();
        response.setContent(page.getContent().stream().<T>map(mapper).toList());
        response.setPage(page.getNumber());
        response.setSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        return response;
    }
}
