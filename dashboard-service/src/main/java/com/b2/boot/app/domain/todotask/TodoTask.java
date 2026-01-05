package com.b2.boot.app.domain.todotask;

import com.b2.boot.core.common.B2Entity;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.io.Serial;

/**
 * todoTask:待办任务
 *
 * @author bk
 * @version 1.0
 * @since 2025/11/12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class TodoTask extends B2Entity {
    @Serial
    private static final long serialVersionUID = 8949865812033066976L;

    private Long id;
    // 创建人
    private Long uid;
    // 任务唯一键
    private String tid;
    // 任务内容
    private String context;
    // 任务类型 0：系统 1：个人
    private String type;
    // 任务优先级
    @TableField(value = "`level`")
    private String level;
    // 创建日期
    private String createDt;
    // 生效日期
    private Long effectTime;
    // 完成时间
    private Long finishTime;
    // 是否生效 0：未生效 1：生效
    private Boolean enabled;
    // 任务状态 0：未开始 1：进行中 2：暂停 3：完成
    @TableField(value = "`status`")
    private String status;
}
