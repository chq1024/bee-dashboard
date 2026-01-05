-- 任务表
-- auto-generated definition
create table mission
(
    id              bigint auto_increment
        primary key,
    mid             varchar(50)      not null comment '任务MID',
    name            varchar(100)     not null comment '任务名称',
    links           varchar(255)     null comment '链接',
    remarks         varchar(255)     null comment '备注',
    status          tinyint(1)       not null,
    begin_time      bigint(11)       null comment '开始时间',
    end_time        bigint(11)       null comment '结束时间',
    ddl_time        bigint(11)       null comment '限定时间',
    expediting_time bigint(11)       null comment '催办时间',
    grade           tinyint(1)       null comment '紧急程度',
    tags            varchar(100)     null comment '标签',
    creator         bigint           not null,
    receives        varchar(100)     null comment '接受者',
    create_time     bigint           not null,
    update_time     bigint           not null,
    version         bigint default 1 not null,
    constraint unique_idx
        unique (mid)
)
    comment '任务表';