-- ----------------------------
-- 学生端独立账号体系升级脚本
-- ----------------------------

set @schema_name = database();

set @column_exists = (
  select count(1) from information_schema.columns
  where table_schema = @schema_name and table_name = 'adm_student' and column_name = 'password_hash'
);
set @ddl = if(@column_exists = 0,
  'alter table adm_student add column password_hash varchar(255) default null comment ''学生端密码哈希'' after register_source',
  'select 1'
);
prepare stmt from @ddl; execute stmt; deallocate prepare stmt;

set @column_exists = (
  select count(1) from information_schema.columns
  where table_schema = @schema_name and table_name = 'adm_student' and column_name = 'login_status'
);
set @ddl = if(@column_exists = 0,
  'alter table adm_student add column login_status char(1) default ''0'' comment ''学生端登录状态（0正常 1禁用）'' after password_hash',
  'select 1'
);
prepare stmt from @ddl; execute stmt; deallocate prepare stmt;

set @column_exists = (
  select count(1) from information_schema.columns
  where table_schema = @schema_name and table_name = 'adm_student' and column_name = 'last_login_time'
);
set @ddl = if(@column_exists = 0,
  'alter table adm_student add column last_login_time datetime default null comment ''最后登录时间'' after login_status',
  'select 1'
);
prepare stmt from @ddl; execute stmt; deallocate prepare stmt;

set @column_exists = (
  select count(1) from information_schema.columns
  where table_schema = @schema_name and table_name = 'adm_student' and column_name = 'pwd_update_time'
);
set @ddl = if(@column_exists = 0,
  'alter table adm_student add column pwd_update_time datetime default null comment ''密码更新时间'' after last_login_time',
  'select 1'
);
prepare stmt from @ddl; execute stmt; deallocate prepare stmt;

set @index_exists = (
  select count(1) from information_schema.statistics
  where table_schema = @schema_name and table_name = 'adm_student' and index_name = 'idx_adm_student_login_status'
);
set @ddl = if(@index_exists = 0,
  'alter table adm_student add key idx_adm_student_login_status (login_status)',
  'select 1'
);
prepare stmt from @ddl; execute stmt; deallocate prepare stmt;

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
