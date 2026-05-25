-- ----------------------------
-- 招生平台体验测试数据
-- 可重复执行：先清理 9000 段测试数据，再重新插入
-- ----------------------------

delete from adm_commission where commission_id between 9001 and 9010;
delete from adm_lead where lead_id between 9001 and 9010;
delete from adm_recommend_preference where preference_id between 9001 and 9010;
delete from adm_student where student_id between 9001 and 9010;
delete from adm_major where major_id between 9001 and 9020;
delete from adm_school where school_id between 9001 and 9010;
delete from adm_referrer where referrer_id between 9001 and 9010;

-- 介绍人：用于 H5 登录和二维码推广
insert into adm_referrer
(referrer_id, referrer_name, phone, promo_code, status, remark, create_by, create_time)
values
(9001, '测试介绍人-张老师', '13870009001', 'GZTEST001', '0', '体验数据：主推介绍人', 'admin', sysdate()),
(9002, '测试介绍人-李老师', '13870009002', 'GZTEST002', '0', '体验数据：已有结算样例', 'admin', sysdate()),
(9003, '测试介绍人-停用账号', '13870009003', 'GZSTOP001', '1', '体验数据：停用介绍人，推广码不可绑定新学生', 'admin', sysdate());

-- 学校：学生端只展示 status=0 的学校，停用学校用于验证过滤
insert into adm_school
(school_id, school_name, district, address, cover_image, contact_phone, recruiter_name, plan_count, score_min, hot_majors, lodging, tuition_min, tuition_max, commission_amount, intro, status, create_by, create_time, remark)
values
(9001, '赣州应用技术职业学校', '章贡区', '赣州市章贡区测试大道 100 号', '', '0797-900001', '刘老师', 320, 380, '新能源汽车、计算机应用、电子商务', '1', 3600.00, 5200.00, 3000.00, '学校以工科与现代服务类专业为主，适合希望尽快掌握就业技能的学生。', '0', 'admin', sysdate(), '体验数据'),
(9002, '赣州现代服务职业学校', '南康区', '赣州市南康区测试路 88 号', '', '0797-900002', '陈老师', 260, 330, '幼儿保育、护理、旅游服务', '1', 3200.00, 4800.00, 3200.00, '学校侧重服务类和民生类专业，课程安排兼顾升学与就业。', '0', 'admin', sysdate(), '体验数据'),
(9003, '赣州智能制造职业学校', '赣县区', '赣州市赣县区科教园测试街 66 号', '', '0797-900003', '黄老师', 220, 420, '工业机器人、数控技术、机电技术', '1', 4200.00, 5600.00, 3500.00, '围绕智能制造产业设置课程，适合动手能力较强、偏工科方向的学生。', '0', 'admin', sysdate(), '体验数据'),
(9004, '赣州数字商贸职业学校', '蓉江新区', '赣州市蓉江新区测试一路 18 号', '', '0797-900004', '王老师', 180, 300, '直播电商、会计事务、平面设计', '2', 2800.00, 4300.00, 2800.00, '学校重点建设商贸与数字媒体方向，适合希望学习电商运营和设计的学生。', '0', 'admin', sysdate(), '体验数据'),
(9005, '赣州停用测试学校', '章贡区', '赣州市章贡区停用测试路 1 号', '', '0797-900005', '停用老师', 100, 260, '测试专业', '0', 2000.00, 3000.00, 1000.00, '该学校为停用测试数据，学生端不应展示。', '1', 'admin', sysdate(), '体验数据');

-- 专业
insert into adm_major
(major_id, school_id, major_name, major_direction, intro, hot_flag, order_num, status, create_by, create_time)
values
(9001, 9001, '新能源汽车运用与维修', '智能制造', '学习新能源汽车检测、维护、基础电控与售后服务。', '1', 1, '0', 'admin', sysdate()),
(9002, 9001, '计算机应用', '信息技术', '学习办公软件、网页基础、数据库基础和常用开发工具。', '1', 2, '0', 'admin', sysdate()),
(9003, 9001, '电子商务', '财经商贸', '学习网店运营、短视频营销、客户服务与数据分析。', '0', 3, '0', 'admin', sysdate()),
(9004, 9002, '护理', '医药卫生', '学习基础护理、健康照护与实训技能。', '1', 1, '0', 'admin', sysdate()),
(9005, 9002, '幼儿保育', '教育服务', '学习幼儿照护、活动组织、保教基础能力。', '1', 2, '0', 'admin', sysdate()),
(9006, 9002, '旅游服务与管理', '旅游服务', '学习酒店服务、导游基础、礼仪与沟通。', '0', 3, '0', 'admin', sysdate()),
(9007, 9003, '工业机器人技术应用', '智能制造', '学习机器人操作、维护、自动化生产线基础。', '1', 1, '0', 'admin', sysdate()),
(9008, 9003, '数控技术应用', '智能制造', '学习数控加工、机械识图、设备操作与维护。', '0', 2, '0', 'admin', sysdate()),
(9009, 9003, '机电技术应用', '智能制造', '学习电工电子、机电设备安装与调试。', '0', 3, '0', 'admin', sysdate()),
(9010, 9004, '直播电商服务', '财经商贸', '学习直播运营、内容策划、商品管理与转化分析。', '1', 1, '0', 'admin', sysdate()),
(9011, 9004, '会计事务', '财经商贸', '学习基础会计、票据处理、财务软件应用。', '0', 2, '0', 'admin', sysdate()),
(9012, 9004, '平面设计', '文化艺术', '学习视觉设计、图片处理、版式与品牌物料制作。', '1', 3, '0', 'admin', sysdate()),
(9013, 9005, '停用学校测试专业', '测试方向', '该专业属于停用学校，不应出现在学生端正常选校流程。', '0', 1, '0', 'admin', sysdate());

-- 学生：覆盖未报名、已报名、已推送、已入学、已结算、无效样例
insert into adm_student
(student_id, student_name, phone, exam_score, district, graduate_school, parent_phone, referrer_id, student_status, register_source, create_by, create_time, remark)
values
(9001, '测试学生-未报名', '13970009001', 365, '章贡区', '章贡测试中学', '13770009001', 9001, '0', 'h5', 'admin', sysdate(), '可用于体验从选校到报名'),
(9002, '测试学生-已报名', '13970009002', 352, '南康区', '南康测试中学', '13770009002', 9001, '1', 'h5', 'admin', sysdate(), '线索状态：已报名'),
(9003, '测试学生-已推送', '13970009003', 430, '赣县区', '赣县测试中学', '13770009003', 9001, '1', 'h5', 'admin', sysdate(), '线索状态：已推送'),
(9004, '测试学生-已入学', '13970009004', 448, '章贡区', '章贡二中测试校区', '13770009004', 9001, '2', 'h5', 'admin', sysdate(), '已入学，佣金待结算'),
(9005, '测试学生-已结算', '13970009005', 335, '南康区', '南康二中测试校区', '13770009005', 9002, '2', 'h5', 'admin', sysdate(), '已结算样例'),
(9006, '测试学生-无效', '13970009006', 298, '蓉江新区', '蓉江测试中学', '13770009006', 9002, '9', 'h5', 'admin', sysdate(), '无效线索样例');

insert into adm_recommend_preference
(preference_id, student_id, lodging_need, tuition_budget, major_direction, remark, create_by, create_time)
values
(9001, 9001, '1', 5000.00, '信息技术', '偏向计算机和可住宿', 'admin', sysdate()),
(9002, 9002, '1', 4800.00, '教育服务', '偏向服务类专业', 'admin', sysdate()),
(9003, 9003, '1', 5600.00, '智能制造', '偏向制造类专业', 'admin', sysdate());

insert into adm_lead
(lead_id, student_id, referrer_id, school_id, lead_status, apply_time, push_time, enroll_time, create_by, create_time, update_by, update_time, remark)
values
(9001, 9002, 9001, 9002, '1', date_sub(sysdate(), interval 4 day), null, null, 'admin', sysdate(), '', null, '已报名，待推送'),
(9002, 9003, 9001, 9003, '2', date_sub(sysdate(), interval 5 day), date_sub(sysdate(), interval 3 day), null, 'admin', sysdate(), 'admin', sysdate(), '已推送，待确认入学'),
(9003, 9004, 9001, 9001, '3', date_sub(sysdate(), interval 8 day), date_sub(sysdate(), interval 7 day), date_sub(sysdate(), interval 1 day), 'admin', sysdate(), 'admin', sysdate(), '已入学，待结算佣金'),
(9004, 9005, 9002, 9002, '4', date_sub(sysdate(), interval 12 day), date_sub(sysdate(), interval 11 day), date_sub(sysdate(), interval 6 day), 'admin', sysdate(), 'admin', sysdate(), '已结算样例'),
(9005, 9006, 9002, 9004, '9', date_sub(sysdate(), interval 10 day), null, null, 'admin', sysdate(), 'admin', sysdate(), '无效样例');

insert into adm_commission
(commission_id, lead_id, student_id, referrer_id, school_id, commission_amount, commission_status, generate_time, settle_time, settle_remark, create_by, create_time, update_by, update_time, remark)
values
(9001, 9003, 9004, 9001, 9001, 3000.00, '0', date_sub(sysdate(), interval 1 day), null, null, 'admin', sysdate(), '', null, '待结算佣金样例'),
(9002, 9004, 9005, 9002, 9002, 3200.00, '1', date_sub(sysdate(), interval 6 day), date_sub(sysdate(), interval 2 day), '线下已结算，测试样例', 'admin', sysdate(), 'admin', sysdate(), '已结算佣金样例');

select 'admission test data ready' as message;
