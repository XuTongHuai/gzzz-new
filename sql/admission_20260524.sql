-- ----------------------------
-- 招生平台业务表、字典和菜单
-- ----------------------------

-- ----------------------------
-- 1、招生介绍人表
-- ----------------------------
create table if not exists adm_referrer (
  referrer_id bigint(20) not null auto_increment comment '介绍人ID',
  referrer_name varchar(50) not null comment '介绍人姓名',
  phone varchar(20) not null comment '手机号',
  promo_code varchar(32) not null comment '推广码',
  password_hash varchar(255) default null comment '介绍人端密码哈希',
  status char(1) default '0' comment '状态（0正常 1停用）',
  remark varchar(500) default null comment '备注',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  primary key (referrer_id),
  unique key uk_adm_referrer_phone (phone),
  unique key uk_adm_referrer_promo_code (promo_code)
) engine=innodb auto_increment=100 comment='招生介绍人表';

-- ----------------------------
-- 2、招生学校表
-- ----------------------------
create table if not exists adm_school (
  school_id bigint(20) not null auto_increment comment '学校ID',
  school_name varchar(100) not null comment '学校名称',
  district varchar(50) default null comment '所在区县',
  address varchar(255) default null comment '地址',
  cover_image varchar(255) default null comment '封面图',
  contact_phone varchar(30) default null comment '联系电话',
  recruiter_name varchar(50) default null comment '招生老师',
  plan_count int default null comment '招生计划',
  score_min int default null comment '录取分数参考',
  hot_majors varchar(255) default null comment '热门专业摘要',
  lodging char(1) default '0' comment '住宿情况（0未知 1可住宿 2不可住宿）',
  tuition_min decimal(10,2) default null comment '最低学费',
  tuition_max decimal(10,2) default null comment '最高学费',
  commission_amount decimal(10,2) default 0.00 comment '返佣金额',
  intro text comment '学校简介',
  status char(1) default '0' comment '状态（0正常 1停用）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (school_id),
  key idx_adm_school_status (status),
  key idx_adm_school_district (district),
  key idx_adm_school_score (score_min)
) engine=innodb auto_increment=100 comment='招生学校表';

-- ----------------------------
-- 3、招生专业表
-- ----------------------------
create table if not exists adm_major (
  major_id bigint(20) not null auto_increment comment '专业ID',
  school_id bigint(20) not null comment '学校ID',
  major_name varchar(100) not null comment '专业名称',
  major_direction varchar(50) default null comment '专业方向',
  intro varchar(1000) default null comment '专业简介',
  hot_flag char(1) default '0' comment '是否热门（0否 1是）',
  order_num int default 0 comment '排序',
  status char(1) default '0' comment '状态（0正常 1停用）',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (major_id),
  key idx_adm_major_school (school_id),
  key idx_adm_major_direction (major_direction)
) engine=innodb auto_increment=100 comment='招生专业表';

-- ----------------------------
-- 4、招生学生表
-- ----------------------------
create table if not exists adm_student (
  student_id bigint(20) not null auto_increment comment '学生ID',
  student_name varchar(50) not null comment '学生姓名',
  phone varchar(20) not null comment '手机号',
  id_card varchar(30) default null comment '身份证号',
  exam_score int not null comment '中考分数',
  district varchar(50) not null comment '所在区县',
  graduate_school varchar(100) default null comment '毕业学校',
  parent_phone varchar(20) default null comment '家长电话',
  referrer_id bigint(20) default null comment '绑定介绍人ID',
  student_status char(1) default '0' comment '学生状态（0未报名 1已报名 2已入学 9无效）',
  register_source varchar(20) default 'h5' comment '注册来源',
  password_hash varchar(255) default null comment '学生端密码哈希',
  login_status char(1) default '0' comment '学生端登录状态（0正常 1禁用）',
  last_login_time datetime default null comment '最后登录时间',
  pwd_update_time datetime default null comment '密码更新时间',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (student_id),
  unique key uk_adm_student_phone (phone),
  key idx_adm_student_referrer (referrer_id),
  key idx_adm_student_status (student_status),
  key idx_adm_student_login_status (login_status)
) engine=innodb auto_increment=100 comment='招生学生表';

-- ----------------------------
-- 5、学生推荐偏好表
-- ----------------------------
create table if not exists adm_recommend_preference (
  preference_id bigint(20) not null auto_increment comment '偏好ID',
  student_id bigint(20) not null comment '学生ID',
  lodging_need char(1) default null comment '住宿需求（1需要 2不需要）',
  tuition_budget decimal(10,2) default null comment '学费预算',
  major_direction varchar(50) default null comment '意向专业方向',
  remark varchar(500) default null comment '备注',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  primary key (preference_id),
  unique key uk_adm_preference_student (student_id)
) engine=innodb auto_increment=100 comment='学生推荐偏好表';

-- ----------------------------
-- 6、学生收藏学校表
-- ----------------------------
create table if not exists adm_student_favorite (
  favorite_id bigint(20) not null auto_increment comment '收藏ID',
  student_id bigint(20) not null comment '学生ID',
  school_id bigint(20) not null comment '学校ID',
  create_time datetime comment '收藏时间',
  primary key (favorite_id),
  unique key uk_adm_student_favorite (student_id, school_id),
  key idx_adm_favorite_student_time (student_id, create_time),
  key idx_adm_favorite_school (school_id)
) engine=innodb auto_increment=100 comment='学生收藏学校表';

-- ----------------------------
-- 7、招生报名线索表
-- ----------------------------
create table if not exists adm_lead (
  lead_id bigint(20) not null auto_increment comment '线索ID',
  student_id bigint(20) not null comment '学生ID',
  referrer_id bigint(20) default null comment '介绍人ID',
  school_id bigint(20) not null comment '报名学校ID',
  lead_status char(1) default '1' comment '线索状态（1已报名 2已推送 3已入学 4已结算 9无效）',
  apply_time datetime comment '报名时间',
  push_time datetime default null comment '推送时间',
  enroll_time datetime default null comment '入学确认时间',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (lead_id),
  key idx_adm_lead_student (student_id),
  key idx_adm_lead_referrer (referrer_id),
  key idx_adm_lead_school (school_id),
  key idx_adm_lead_status (lead_status)
) engine=innodb auto_increment=100 comment='招生报名线索表';

-- ----------------------------
-- 8、招生佣金记录表
-- ----------------------------
create table if not exists adm_commission (
  commission_id bigint(20) not null auto_increment comment '佣金ID',
  lead_id bigint(20) not null comment '线索ID',
  student_id bigint(20) not null comment '学生ID',
  referrer_id bigint(20) default null comment '介绍人ID',
  school_id bigint(20) not null comment '学校ID',
  commission_amount decimal(10,2) not null comment '佣金金额',
  commission_status char(1) default '0' comment '佣金状态（0待结算 1已结算 9无效）',
  generate_time datetime comment '生成时间',
  settle_time datetime default null comment '结算时间',
  settle_remark varchar(500) default null comment '结算备注',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (commission_id),
  unique key uk_adm_commission_lead (lead_id),
  key idx_adm_commission_referrer (referrer_id),
  key idx_adm_commission_status (commission_status)
) engine=innodb auto_increment=100 comment='招生佣金记录表';

-- ----------------------------
-- 9、招生字典数据
-- ----------------------------
delete from sys_dict_data where dict_type in (
  'adm_referrer_status',
  'adm_school_status',
  'adm_student_status',
  'adm_lead_status',
  'adm_commission_status',
  'adm_lodging',
  'adm_hot_flag'
);

delete from sys_dict_type where dict_type in (
  'adm_referrer_status',
  'adm_school_status',
  'adm_student_status',
  'adm_lead_status',
  'adm_commission_status',
  'adm_lodging',
  'adm_hot_flag'
);

insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
values ('介绍人状态', 'adm_referrer_status', '0', 'admin', sysdate(), '', null, '招生介绍人状态列表');
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
values ('招生学校状态', 'adm_school_status', '0', 'admin', sysdate(), '', null, '招生学校状态列表');
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
values ('招生学生状态', 'adm_student_status', '0', 'admin', sysdate(), '', null, '招生学生状态列表');
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
values ('报名线索状态', 'adm_lead_status', '0', 'admin', sysdate(), '', null, '报名线索状态列表');
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
values ('佣金状态', 'adm_commission_status', '0', 'admin', sysdate(), '', null, '佣金状态列表');
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
values ('住宿情况', 'adm_lodging', '0', 'admin', sysdate(), '', null, '招生学校住宿情况列表');
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
values ('是否热门', 'adm_hot_flag', '0', 'admin', sysdate(), '', null, '招生专业是否热门列表');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (1, '正常', '0', 'adm_referrer_status', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (2, '停用', '1', 'adm_referrer_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '停用');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (1, '正常', '0', 'adm_school_status', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (2, '停用', '1', 'adm_school_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '停用');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (1, '未报名', '0', 'adm_student_status', '', 'info', 'Y', '0', 'admin', sysdate(), '', null, '未报名');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (2, '已报名', '1', 'adm_student_status', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '已报名');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (3, '已入学', '2', 'adm_student_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '已入学');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (9, '无效', '9', 'adm_student_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '无效');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (1, '已报名', '1', 'adm_lead_status', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '已报名');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (2, '已推送', '2', 'adm_lead_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '已推送');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (3, '已入学', '3', 'adm_lead_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '已入学');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (4, '已结算', '4', 'adm_lead_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '已结算');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (9, '无效', '9', 'adm_lead_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '无效');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (1, '待结算', '0', 'adm_commission_status', '', 'warning', 'Y', '0', 'admin', sysdate(), '', null, '待结算');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (2, '已结算', '1', 'adm_commission_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '已结算');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (9, '无效', '9', 'adm_commission_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '无效');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (1, '未知', '0', 'adm_lodging', '', 'info', 'Y', '0', 'admin', sysdate(), '', null, '未知');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (2, '可住宿', '1', 'adm_lodging', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '可住宿');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (3, '不可住宿', '2', 'adm_lodging', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '不可住宿');

insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (1, '否', '0', 'adm_hot_flag', '', 'info', 'Y', '0', 'admin', sysdate(), '', null, '否');
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
values (2, '是', '1', 'adm_hot_flag', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '是');

-- ----------------------------
-- 10、招生管理菜单和按钮权限
-- ----------------------------
delete from sys_role_menu where menu_id in (
  2200, 2201, 2202, 2203, 2204, 2205, 2206,
  2211, 2212, 2213, 2214, 2215,
  2221, 2222, 2223, 2224, 2225,
  2231, 2232, 2233, 2234, 2235,
  2241, 2242, 2243, 2244,
  2251, 2252, 2253, 2254,
  2261, 2262, 2263
);
delete from sys_menu where menu_id in (
  2200, 2201, 2202, 2203, 2204, 2205, 2206,
  2211, 2212, 2213, 2214, 2215,
  2221, 2222, 2223, 2224, 2225,
  2231, 2232, 2233, 2234, 2235,
  2241, 2242, 2243, 2244,
  2251, 2252, 2253, 2254,
  2261, 2262, 2263
);

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2200, '招生管理', 0, 4, 'admission', null, '', '', 1, 0, 'M', '0', '0', '', 'education', 'admin', sysdate(), '', null, '招生管理目录');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2201, '学校管理', 2200, 1, 'school', 'admission/school/index', '', '', 1, 0, 'C', '0', '0', 'admission:school:list', 'school', 'admin', sysdate(), '', null, '学校管理菜单');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2202, '专业管理', 2200, 2, 'major', 'admission/major/index', '', '', 1, 0, 'C', '0', '0', 'admission:major:list', 'dict', 'admin', sysdate(), '', null, '专业管理菜单');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2203, '介绍人管理', 2200, 3, 'referrer', 'admission/referrer/index', '', '', 1, 0, 'C', '0', '0', 'admission:referrer:list', 'peoples', 'admin', sysdate(), '', null, '介绍人管理菜单');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2204, '学生管理', 2200, 4, 'student', 'admission/student/index', '', '', 1, 0, 'C', '0', '0', 'admission:student:list', 'user', 'admin', sysdate(), '', null, '学生管理菜单');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2205, '报名线索', 2200, 5, 'lead', 'admission/lead/index', '', '', 1, 0, 'C', '0', '0', 'admission:lead:list', 'form', 'admin', sysdate(), '', null, '报名线索菜单');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2206, '佣金台账', 2200, 6, 'commission', 'admission/commission/index', '', '', 1, 0, 'C', '0', '0', 'admission:commission:list', 'money', 'admin', sysdate(), '', null, '佣金台账菜单');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2211, '学校查询', 2201, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:school:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2212, '学校新增', 2201, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:school:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2213, '学校修改', 2201, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:school:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2214, '学校删除', 2201, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:school:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2215, '学校导出', 2201, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:school:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2221, '专业查询', 2202, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:major:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2222, '专业新增', 2202, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:major:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2223, '专业修改', 2202, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:major:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2224, '专业删除', 2202, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:major:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2225, '专业导出', 2202, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:major:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2231, '介绍人查询', 2203, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:referrer:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2232, '介绍人新增', 2203, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:referrer:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2233, '介绍人修改', 2203, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:referrer:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2234, '介绍人删除', 2203, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:referrer:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2235, '介绍人导出', 2203, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:referrer:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2241, '学生查询', 2204, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:student:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2243, '学生修改', 2204, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:student:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2244, '学生导出', 2204, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:student:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2251, '线索查询', 2205, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:lead:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2253, '线索修改', 2205, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:lead:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2254, '线索导出', 2205, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:lead:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2261, '佣金查询', 2206, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:commission:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2262, '佣金修改', 2206, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:commission:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values (2263, '佣金导出', 2206, 5, '#', '', '', '', 1, 0, 'F', '0', '0', 'admission:commission:export', '#', 'admin', sysdate(), '', null, '');
