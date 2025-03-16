# 数据库初始化

-- 创建库
create database if not exists sakura_oj;

-- 切换库
use sakura_oj;

-- 用户表
create table if not exists user
(
    id            bigint auto_increment comment 'id' primary key,
    user_account  varchar(256)                         not null comment '账号',
    user_password varchar(512)                         not null comment '密码',
    union_id      varchar(256)                         null comment '微信开放平台id',
    mp_open_id    varchar(256)                         null comment '公众号openId',
    user_name     varchar(256)                         null comment '用户昵称',
    user_avatar   varchar(1024)                        null comment '用户头像',
    user_profile  varchar(512)                         null comment '用户简介',
    user_role     varchar(8) default 'user'            not null comment '用户角色：user/admin/ban',
    create_time   datetime   default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time   datetime   default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete     tinyint    default 0                 not null comment '是否删除',
    index idx_union_id (union_id),
    index idx_user_account (user_account)
) comment '用户' collate = utf8mb4_unicode_ci;
-- 系统默认管理员
INSERT INTO user (id, user_account, user_password, user_name, user_avatar, user_profile, user_role)
VALUES (1, 'admin', '295de96133e5e95bb04afaf51911e257', 'admin', null, 'admin', 'admin');

-- 题目表
create table if not exists problem
(
    id           bigint auto_increment comment 'id' primary key,
    title        varchar(512)                       null comment '标题',
    content      text                               null comment '内容',
    submit_num   int      default 0                 not null comment '提交数',
    accepted_num int      default 0                 not null comment '通过数',
    difficulty   char(6)  default 'EASY'            not null comment '难度；EASY简单，MEDIUM中等，HARD困难',
    judge_config text                               null comment '判题配置（json 对象）',
    user_id      bigint                             not null comment '创建用户 id',
    status       tinyint  default 0                 not null comment '题目状态：0-默认，1-已发布',
    create_time  datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time  datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete    tinyint  default 0                 not null comment '是否删除',
    index idx_user_id (user_id)
) comment '题目' collate = utf8mb4_unicode_ci;

-- 题目标签关联表
create table if not exists problem_tag
(
    id         bigint auto_increment comment 'id' primary key,
    problem_id bigint not null comment '题目id',
    tag_id     bigint not null comment '标签id',
    index idx_problem_id (problem_id),
    index idx_tag_id (tag_id)
) comment '题目标签关联表' collate = utf8mb4_unicode_ci;

-- 题目测试用例关联表
create table if not exists problem_judge_case
(
    id         bigint auto_increment comment 'id' primary key,
    problem_id bigint not null comment '题目id',
    input      text   not null comment '输入用例',
    output     text   not null comment '输出用例',
    index idx_problem_id (problem_id)
) comment '题目测试用例表' collate = utf8mb4_unicode_ci;


-- 题目提交
create table if not exists problem_submit
(
    id          bigint auto_increment comment 'id' primary key,
    problem_id  bigint                             not null comment '题目 id',
    user_id     bigint                             not null comment '提交用户',
    language    varchar(32)                        not null comment '代码的语言',
    code        text                               not null comment '用户代码',
    judge_info  text                               null comment '判题信息（json 对象）',
    status      tinyint  default 0                 not null comment '判题状态；0-待判题，1 判题中, 2-通过，3-失败',
    create_time datetime default CURRENT_TIMESTAMP not null comment '提交时间',
    update_time datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_problem_id (problem_id),
    index idx_user_id (user_id)
) comment '题目提交表';

-- 题解表
create table if not exists problem_solution
(
    id          bigint auto_increment comment 'id' primary key,
    problem_id  bigint                             not null comment '题目 id',
    user_id     bigint                             not null comment '提交用户',
    title       char(32)                           not null comment '题解标题',
    content     text                               not null comment '题解内容',
    views       int(11)  default 0                 not null comment '查看数量',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_problem_id (problem_id),
    index idx_user_id (user_id)
) comment '题目题解表';

-- 题解标签关联表
create table if not exists solution_tag
(
    id          bigint auto_increment comment 'id' primary key,
    solution_id bigint not null comment '题解id',
    tag_id      bigint not null comment '标签id',
    index idx_solution_id (solution_id),
    index idx_tag_id (tag_id)
) comment '题解标签关联表' collate = utf8mb4_unicode_ci;


-- 题解评论表
create table if not exists solution_comment
(
    id            bigint auto_increment comment 'id' primary key,
    parent_Id     bigint                             null comment '父级id',
    solution_id   bigint                             not null comment '题目 id',
    user_id       bigint                             not null comment '评论用户',
    reply_user_id bigint                             null comment '被回复用户id',
    content       text                               not null comment '评论内容',
    create_time   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time   datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_solution_id (solution_id, parent_Id),
    index idx_user_id (user_id)
) comment '题目题解表';

-- 标签表
create table if not exists tag
(
    id       bigint auto_increment comment 'id' primary key,
    name     varchar(64)      not null comment '标签名称',
    category int(2) default 0 not null comment '标签分类（0: 基本; 1: 算法; 2：基本数据结构；3：高级数据结构；4：技巧；5: 数学；6:其他；7：语言）',
    unique index idx_name (name)
) comment '标签表' collate = utf8mb4_unicode_ci;


