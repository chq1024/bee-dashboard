package com.b2.boot.app.Infrastructure.form;

import com.b2.boot.app.Infrastructure.dto.BoardDTO;
import com.b2.boot.core.annotions.validategroup.B2CreateGroup;
import com.b2.boot.core.annotions.validategroup.B2UpdateGroup;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DashboardRequest {
    @NotEmpty(groups = {B2CreateGroup.class, B2UpdateGroup.class},message = "名称不能为空")
    private String name;
    @NotEmpty(groups = {B2CreateGroup.class},message = "tab不能为空")
    private String tab;
    @Valid
    private BoardDTO.BoardExpress express;
    @Valid
    private List<BoardDTO.BoardOrderBy> orderBy;
    private String groups;
}
