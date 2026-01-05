package com.b2.boot.app.Infrastructure.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class BoardDTO extends DTOTimeVersion {
    private Long id;
    private String bid;
    private String name;
    private String tab;
    @Builder.Default
    private List<BoardField> fields = new ArrayList<>();
    private BoardExpress express;
    private String groups;
    private List<BoardOrderBy> orderBy;
    private Integer display;
    private Long creator;

    @Data
    public static class BoardField {
        private String field;
        private String title;
        private String width;
    }

    @Data
    public static class BoardExpress {
        @Pattern(regexp = "and|or", message = "条件筛选只能为所有或任一")
        private String comb;
        @Valid
        private List<BoardExpressItem> expresses;

        @Data
        public static class BoardExpressItem {
            @NotEmpty(message = "请选择筛选字段")
            private String field;
            private String opt;
            @KeyWords(value = KeyWordsEnum.QUERY,groups = {B2CreateGroup.class, B2UpdateGroup.class})
            private String value;
        }
    }

    @Data
    public static class BoardOrderBy {
        @NotEmpty(message = "请选择排序字段")
        private String field;
        private Boolean asc;
    }

}
