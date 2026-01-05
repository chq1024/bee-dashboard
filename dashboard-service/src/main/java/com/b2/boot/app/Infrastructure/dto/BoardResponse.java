package com.b2.boot.app.Infrastructure.dto;

import lombok.Data;

import java.util.List;

@Data
public class BoardResponse<T> {

    private List<BoardDTO.BoardField> fields;
    private BoardData<T> data;
    private Long version;

    @Data
    public static class BoardData<T> {
        private List<T> data;
        private Long total;
        private Long page;
        private Integer size;
    }
}
