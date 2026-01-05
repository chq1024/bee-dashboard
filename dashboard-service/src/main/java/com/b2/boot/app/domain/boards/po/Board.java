package com.b2.boot.app.domain.boards.po;

import com.b2.boot.core.common.B2DomainTime;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "board",autoResultMap = true)
public class Board extends B2DomainTime {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String bid;
    @TableField("`name`")
    private String name;
    private String tab;
    @TableField("`fields`")
    private String fields;
    private String express;
    @TableField(value = "`groups`")
    private String groups;
    private String orderBy;
    private Integer display;
    private Long creator;
}
