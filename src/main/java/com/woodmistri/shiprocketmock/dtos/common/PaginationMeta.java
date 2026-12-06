package com.woodmistri.shiprocketmock.dtos.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginationMeta {

    private Pagination pagination;

    public static PaginationMeta of(long total, int count, int perPage, int currentPage, int totalPages, String baseUrl) {
        Map<String, String> links = new LinkedHashMap<>();
        if (currentPage < totalPages && baseUrl != null) {
            links.put("next", baseUrl + "?page=" + (currentPage + 1));
        }
        if (currentPage > 1 && baseUrl != null) {
            links.put("previous", baseUrl + "?page=" + (currentPage - 1));
        }
        return PaginationMeta.builder()
                .pagination(Pagination.builder()
                        .total(total)
                        .count(count)
                        .perPage(perPage)
                        .currentPage(currentPage)
                        .totalPages(Math.max(totalPages, 1))
                        .links(links)
                        .build())
                .build();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Pagination {
        private long total;
        private int count;

        @JsonProperty("per_page")
        private int perPage;

        @JsonProperty("current_page")
        private int currentPage;

        @JsonProperty("total_pages")
        private int totalPages;

        private Map<String, String> links;
    }
}
