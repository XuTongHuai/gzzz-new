-- ----------------------------
-- 介绍人 H5 账号密码登录升级脚本
-- 历史数据 password_hash 允许为空；为空时系统兼容手机号后 6 位作为初始密码。
-- ----------------------------

set @schema_name = database();

set @column_exists = (
  select count(1) from information_schema.columns
  where table_schema = @schema_name and table_name = 'adm_referrer' and column_name = 'password_hash'
);
set @ddl = if(@column_exists = 0,
  'alter table adm_referrer add column password_hash varchar(255) default null comment ''介绍人端密码哈希'' after promo_code',
  'select 1'
);
prepare stmt from @ddl; execute stmt; deallocate prepare stmt;
