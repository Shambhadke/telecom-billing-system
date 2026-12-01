package com.nexustel.common.dto;

public record PageMeta(long total, int page, int limit, int totalPages) {
    public static PageMeta of(long total, int page, int limit) {
        int pages = limit <= 0 ? 1 : (int) Math.ceil(total / (double) limit);
        if (pages == 0) {
            pages = 1;
        }
        return new PageMeta(total, page, limit, pages);
    }
}
