# 赣州职专招生推荐平台 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the MVP admission platform that supports referrer-student binding, school browsing/recommendation, student school application, admin lead workflow, and offline commission ledger.

**Architecture:** Add a focused `ruoyi-admission` backend module for admission business entities and services, wire it into `ruoyi-admin`, and expose both admin APIs and public H5 APIs. Reuse RuoYi-Vue admin patterns for management pages, while adding dedicated mobile H5 routes and scoped styles for the student and referrer experiences.

**Tech Stack:** Spring Boot 4, Java 17, MyBatis XML, MySQL, RuoYi common/framework, Vue 2, Vue Router 3, Vuex, Element UI, existing RuoYi frontend utilities/components.

---

## Source References

- Business design: `docs/superpowers/specs/2026-05-24-vocational-school-admission-platform-design.md`
- UI design archive: `docs/superpowers/specs/2026-05-24-admission-platform-ui-design.md`
- V2 prototype: `docs/prototypes/admission-platform-prototype-v2.html`
- Existing CRUD pattern: `ruoyi-ui/src/views/system/post/index.vue`, `ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/SysPostController.java`, `ruoyi-system/src/main/resources/mapper/system/SysPostMapper.xml`

## Scope Check

This plan covers one deployable MVP across three surfaces:

- Admin management inside the existing RuoYi-Vue application.
- Student H5 routes inside the same Vue build.
- Referrer H5 routes inside the same Vue build.

Out of scope for this implementation: school-side portal, WeChat mini program, online payments, payout uploads, multi-level commission, settlement batches, and full assessment-question recommendation.

## File Structure

### Backend

- Create `ruoyi-admission/pom.xml`: business module dependencies.
- Modify `pom.xml`: add `ruoyi-admission` module and dependency management entry.
- Modify `ruoyi-admin/pom.xml`: depend on `ruoyi-admission`.
- Create `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/*`: domain models.
- Create `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/*`: MyBatis mapper interfaces.
- Create `ruoyi-admission/src/main/resources/mapper/admission/*Mapper.xml`: SQL mappings.
- Create `ruoyi-admission/src/main/java/com/ruoyi/admission/service/*`: service interfaces.
- Create `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/*`: service implementations.
- Create `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo/*`: H5/admin view objects.
- Create `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/*`: request bodies for H5 flows.
- Create `ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/*Controller.java`: admin controllers.
- Create `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/*Controller.java`: public H5 controllers.
- Create `sql/admission_20260524.sql`: admission schema, dictionaries, and menu seed data.

### Frontend Admin

- Create `ruoyi-ui/src/api/admission/*.js`: admin API clients.
- Create `ruoyi-ui/src/views/admission/school/index.vue`: school management.
- Create `ruoyi-ui/src/views/admission/major/index.vue`: major management.
- Create `ruoyi-ui/src/views/admission/referrer/index.vue`: referrer management.
- Create `ruoyi-ui/src/views/admission/student/index.vue`: student management and referrer reassignment.
- Create `ruoyi-ui/src/views/admission/lead/index.vue`: application lead workflow.
- Create `ruoyi-ui/src/views/admission/commission/index.vue`: commission ledger.

### Frontend H5

- Create `ruoyi-ui/src/api/h5/admission.js`: public H5 APIs.
- Create `ruoyi-ui/src/views/h5/admission/student/register.vue`: student register/bind page.
- Create `ruoyi-ui/src/views/h5/admission/student/schools.vue`: school list/recommendation page.
- Create `ruoyi-ui/src/views/h5/admission/student/schoolDetail.vue`: school detail/application page.
- Create `ruoyi-ui/src/views/h5/admission/student/success.vue`: application success page.
- Create `ruoyi-ui/src/views/h5/admission/referrer/login.vue`: referrer login page.
- Create `ruoyi-ui/src/views/h5/admission/referrer/dashboard.vue`: referrer stats page.
- Create `ruoyi-ui/src/views/h5/admission/referrer/promo.vue`: QR/link page.
- Create `ruoyi-ui/src/views/h5/admission/referrer/students.vue`: read-only student list.
- Create `ruoyi-ui/src/assets/styles/admission-h5.scss`: scoped H5 visual system.
- Modify `ruoyi-ui/src/router/index.js`: add hidden H5 routes.

---

## Task 1: Admission Database Schema And Seed Data

**Files:**
- Create: `sql/admission_20260524.sql`

- [ ] **Step 1: Create the admission schema SQL file**

Add tables with RuoYi-style audit fields and MySQL indexes:

```sql
-- 招生介绍人
create table adm_referrer (
  referrer_id bigint(20) not null auto_increment comment '介绍人ID',
  referrer_name varchar(50) not null comment '介绍人姓名',
  phone varchar(20) not null comment '手机号',
  promo_code varchar(32) not null comment '推广码',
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

-- 学校信息
create table adm_school (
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
  create_by varchar(64) default '',
  create_time datetime,
  update_by varchar(64) default '',
  update_time datetime,
  remark varchar(500) default null,
  primary key (school_id),
  key idx_adm_school_status (status),
  key idx_adm_school_district (district),
  key idx_adm_school_score (score_min)
) engine=innodb auto_increment=100 comment='招生学校表';

-- 专业信息
create table adm_major (
  major_id bigint(20) not null auto_increment comment '专业ID',
  school_id bigint(20) not null comment '学校ID',
  major_name varchar(100) not null comment '专业名称',
  major_direction varchar(50) default null comment '专业方向',
  intro varchar(1000) default null comment '专业简介',
  hot_flag char(1) default '0' comment '是否热门（0否 1是）',
  order_num int default 0 comment '排序',
  status char(1) default '0' comment '状态（0正常 1停用）',
  create_by varchar(64) default '',
  create_time datetime,
  update_by varchar(64) default '',
  update_time datetime,
  remark varchar(500) default null,
  primary key (major_id),
  key idx_adm_major_school (school_id),
  key idx_adm_major_direction (major_direction)
) engine=innodb auto_increment=100 comment='招生专业表';

-- 学生档案
create table adm_student (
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
  create_by varchar(64) default '',
  create_time datetime,
  update_by varchar(64) default '',
  update_time datetime,
  remark varchar(500) default null,
  primary key (student_id),
  unique key uk_adm_student_phone (phone),
  key idx_adm_student_referrer (referrer_id),
  key idx_adm_student_status (student_status)
) engine=innodb auto_increment=100 comment='招生学生表';

-- 推荐偏好
create table adm_recommend_preference (
  preference_id bigint(20) not null auto_increment comment '偏好ID',
  student_id bigint(20) not null comment '学生ID',
  lodging_need char(1) default null comment '住宿需求（1需要 2不需要）',
  tuition_budget decimal(10,2) default null comment '学费预算',
  major_direction varchar(50) default null comment '意向专业方向',
  remark varchar(500) default null,
  create_time datetime,
  update_time datetime,
  primary key (preference_id),
  unique key uk_adm_preference_student (student_id)
) engine=innodb auto_increment=100 comment='学生推荐偏好表';

-- 报名线索
create table adm_lead (
  lead_id bigint(20) not null auto_increment comment '线索ID',
  student_id bigint(20) not null comment '学生ID',
  referrer_id bigint(20) default null comment '介绍人ID',
  school_id bigint(20) not null comment '报名学校ID',
  lead_status char(1) default '1' comment '线索状态（1已报名 2已推送 3已入学 4已结算 9无效）',
  apply_time datetime comment '报名时间',
  push_time datetime default null comment '推送时间',
  enroll_time datetime default null comment '入学确认时间',
  create_by varchar(64) default '',
  create_time datetime,
  update_by varchar(64) default '',
  update_time datetime,
  remark varchar(500) default null,
  primary key (lead_id),
  key idx_adm_lead_student (student_id),
  key idx_adm_lead_referrer (referrer_id),
  key idx_adm_lead_school (school_id),
  key idx_adm_lead_status (lead_status)
) engine=innodb auto_increment=100 comment='招生报名线索表';

-- 佣金记录
create table adm_commission (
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
  create_by varchar(64) default '',
  create_time datetime,
  update_by varchar(64) default '',
  update_time datetime,
  remark varchar(500) default null,
  primary key (commission_id),
  unique key uk_adm_commission_lead (lead_id),
  key idx_adm_commission_referrer (referrer_id),
  key idx_adm_commission_status (commission_status)
) engine=innodb auto_increment=100 comment='招生佣金记录表';
```

- [ ] **Step 2: Add dictionaries and menu seed SQL**

Add `sys_dict_type` / `sys_dict_data` rows for:

```text
adm_referrer_status: 0正常, 1停用
adm_school_status: 0正常, 1停用
adm_student_status: 0未报名, 1已报名, 2已入学, 9无效
adm_lead_status: 1已报名, 2已推送, 3已入学, 4已结算, 9无效
adm_commission_status: 0待结算, 1已结算, 9无效
adm_lodging: 0未知, 1可住宿, 2不可住宿
adm_hot_flag: 0否, 1是
```

Add `sys_menu` rows for parent `招生管理` and children `学校管理`、`专业管理`、`介绍人管理`、`学生管理`、`报名线索`、`佣金台账`. Permission strings:

```text
admission:school:list/add/edit/remove/export/query
admission:major:list/add/edit/remove/export/query
admission:referrer:list/add/edit/remove/export/query
admission:student:list/edit/export/query
admission:lead:list/edit/export/query
admission:commission:list/edit/export/query
```

- [ ] **Step 3: Verify SQL syntax manually**

Run the SQL in a local MySQL client against a disposable database:

```bash
mysql -uroot -p gzzz_test < sql/admission_20260524.sql
```

Expected: all tables and menu/dict rows created without syntax errors.

- [ ] **Step 4: Commit database seed**

```bash
git add sql/admission_20260524.sql
git commit -m "feat: add admission database schema"
```

---

## Task 2: Backend Module Scaffold

**Files:**
- Create: `ruoyi-admission/pom.xml`
- Modify: `pom.xml`
- Modify: `ruoyi-admin/pom.xml`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmReferrer.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmSchool.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmMajor.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmStudent.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmRecommendPreference.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmLead.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmCommission.java`

- [ ] **Step 1: Add the Maven module**

Create `ruoyi-admission/pom.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://www.w3.org/2001/XMLSchema-instance">
    <parent>
        <artifactId>ruoyi</artifactId>
        <groupId>com.ruoyi</groupId>
        <version>3.9.2</version>
    </parent>
    <modelVersion>4.0.0</modelVersion>
    <artifactId>ruoyi-admission</artifactId>
    <description>admission 招生业务模块</description>
    <dependencies>
        <dependency>
            <groupId>com.ruoyi</groupId>
            <artifactId>ruoyi-common</artifactId>
        </dependency>
    </dependencies>
</project>
```

Modify root `pom.xml`:

```xml
<module>ruoyi-admission</module>
```

Add dependency management entry:

```xml
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>ruoyi-admission</artifactId>
    <version>${ruoyi.version}</version>
</dependency>
```

Modify `ruoyi-admin/pom.xml` dependencies:

```xml
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>ruoyi-admission</artifactId>
</dependency>
```

- [ ] **Step 2: Create domain models**

Use RuoYi model style:

```java
package com.ruoyi.admission.domain;

import java.math.BigDecimal;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

public class AdmSchool extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long schoolId;

    @Excel(name = "学校名称")
    private String schoolName;

    @Excel(name = "所在区县")
    private String district;

    private String address;
    private String coverImage;
    private String contactPhone;
    private String recruiterName;
    private Integer planCount;
    private Integer scoreMin;
    private String hotMajors;
    private String lodging;
    private BigDecimal tuitionMin;
    private BigDecimal tuitionMax;
    private BigDecimal commissionAmount;
    private String intro;
    private String status;

    public Long getSchoolId() { return schoolId; }
    public void setSchoolId(Long schoolId) { this.schoolId = schoolId; }
    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    // Add getters, setters, and toString for every declared field before compiling.
}
```

Create `AdmReferrer`、`AdmMajor`、`AdmStudent`、`AdmRecommendPreference`、`AdmLead`、`AdmCommission` with fields matching `sql/admission_20260524.sql`. Extend `BaseEntity` for these classes so `createBy`、`createTime`、`updateBy`、`updateTime`、`remark` stay consistent with RuoYi.

- [ ] **Step 3: Compile module wiring**

Run:

```bash
mvn -pl ruoyi-admission -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 4: Commit module scaffold**

```bash
git add pom.xml ruoyi-admin/pom.xml ruoyi-admission
git commit -m "feat: scaffold admission backend module"
```

---

## Task 3: School And Major Management Backend

**Files:**
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmSchoolMapper.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmMajorMapper.java`
- Create: `ruoyi-admission/src/main/resources/mapper/admission/AdmSchoolMapper.xml`
- Create: `ruoyi-admission/src/main/resources/mapper/admission/AdmMajorMapper.xml`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmSchoolService.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmMajorService.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmSchoolServiceImpl.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmMajorServiceImpl.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/AdmSchoolController.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/AdmMajorController.java`

- [ ] **Step 1: Add mapper interfaces**

Implement RuoYi CRUD signatures:

```java
public interface AdmSchoolMapper
{
    public AdmSchool selectAdmSchoolBySchoolId(Long schoolId);
    public List<AdmSchool> selectAdmSchoolList(AdmSchool admSchool);
    public int insertAdmSchool(AdmSchool admSchool);
    public int updateAdmSchool(AdmSchool admSchool);
    public int deleteAdmSchoolBySchoolId(Long schoolId);
    public int deleteAdmSchoolBySchoolIds(Long[] schoolIds);
}
```

Create equivalent `AdmMajorMapper`.

- [ ] **Step 2: Add MyBatis XML mappings**

Use dynamic `where` filters for `schoolName`、`district`、`status`、`scoreMin`. For major, filter by `schoolId`、`majorName`、`majorDirection`、`hotFlag`、`status`.

- [ ] **Step 3: Add services**

Service implementation must set timestamps through SQL `sysdate()` in mapper XML, matching existing RuoYi XML style. Keep service logic thin for school/major CRUD.

- [ ] **Step 4: Add admin controllers**

Controller pattern:

```java
@RestController
@RequestMapping("/admission/school")
public class AdmSchoolController extends BaseController
{
    @Autowired
    private IAdmSchoolService admSchoolService;

    @PreAuthorize("@ss.hasPermi('admission:school:list')")
    @GetMapping("/list")
    public TableDataInfo list(AdmSchool admSchool)
    {
        startPage();
        return getDataTable(admSchoolService.selectAdmSchoolList(admSchool));
    }
}
```

Add `getInfo`、`add`、`edit`、`remove`、`export` endpoints with RuoYi `@Log`, `BusinessType`, `ExcelUtil`, `toAjax`.

- [ ] **Step 5: Compile and smoke test**

Run:

```bash
mvn -pl ruoyi-admin -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 6: Commit school and major backend**

```bash
git add ruoyi-admission ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission
git commit -m "feat: add admission school and major APIs"
```

---

## Task 4: Referrer And Student Binding Backend

**Files:**
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmReferrerMapper.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmStudentMapper.java`
- Create: `ruoyi-admission/src/main/resources/mapper/admission/AdmReferrerMapper.xml`
- Create: `ruoyi-admission/src/main/resources/mapper/admission/AdmStudentMapper.xml`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmReferrerService.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmStudentService.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmReferrerServiceImpl.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmStudentServiceImpl.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/StudentRegisterBo.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/AdmReferrerController.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/AdmStudentController.java`

- [ ] **Step 1: Implement referrer CRUD and promo code generation**

In `AdmReferrerServiceImpl.insertAdmReferrer`, generate `promoCode` if absent:

```java
private String generatePromoCode()
{
    return "R" + System.currentTimeMillis();
}
```

Before insert, check phone and promo code uniqueness through mapper methods.

- [ ] **Step 2: Implement student register binding**

Create `StudentRegisterBo`:

```java
public class StudentRegisterBo
{
    private String studentName;
    private String phone;
    private Integer examScore;
    private String district;
    private String graduateSchool;
    private String parentPhone;
    private String promoCode;
    // getters/setters
}
```

Add service method:

```java
public AdmStudent registerByPromoCode(StudentRegisterBo bo)
{
    AdmStudent existing = studentMapper.selectAdmStudentByPhone(bo.getPhone());
    if (existing != null)
    {
        return existing;
    }
    AdmReferrer referrer = referrerMapper.selectAdmReferrerByPromoCode(bo.getPromoCode());
    if (referrer == null || "1".equals(referrer.getStatus()))
    {
        throw new ServiceException("推广链接不可用");
    }
    AdmStudent student = new AdmStudent();
    student.setStudentName(bo.getStudentName());
    student.setPhone(bo.getPhone());
    student.setExamScore(bo.getExamScore());
    student.setDistrict(bo.getDistrict());
    student.setGraduateSchool(bo.getGraduateSchool());
    student.setParentPhone(bo.getParentPhone());
    student.setReferrerId(referrer.getReferrerId());
    student.setStudentStatus("0");
    student.setRegisterSource("h5");
    studentMapper.insertAdmStudent(student);
    return student;
}
```

- [ ] **Step 3: Implement admin referrer reassignment**

Add `AdmStudentController` endpoint:

```java
@PreAuthorize("@ss.hasPermi('admission:student:edit')")
@Log(title = "学生管理", businessType = BusinessType.UPDATE)
@PutMapping("/{studentId}/referrer/{referrerId}")
public AjaxResult changeReferrer(@PathVariable Long studentId, @PathVariable Long referrerId)
{
    return toAjax(admStudentService.changeReferrer(studentId, referrerId, getUsername()));
}
```

Service must verify student and referrer exist, then update `referrer_id` and `update_by`.

- [ ] **Step 4: Compile**

Run:

```bash
mvn -pl ruoyi-admin -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 5: Commit referrer/student backend**

```bash
git add ruoyi-admission ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission
git commit -m "feat: add referrer and student binding APIs"
```

---

## Task 5: Lead And Commission Workflow Backend

**Files:**
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmLeadMapper.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmCommissionMapper.java`
- Create: `ruoyi-admission/src/main/resources/mapper/admission/AdmLeadMapper.xml`
- Create: `ruoyi-admission/src/main/resources/mapper/admission/AdmCommissionMapper.xml`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmLeadService.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmCommissionService.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmLeadServiceImpl.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmCommissionServiceImpl.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/ApplySchoolBo.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/AdmLeadController.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/AdmCommissionController.java`

- [ ] **Step 1: Implement application creation**

Create `ApplySchoolBo`:

```java
public class ApplySchoolBo
{
    private Long studentId;
    private Long schoolId;
    private String remark;
    // getters/setters
}
```

In `AdmLeadServiceImpl.applySchool`:

- Verify student exists.
- Verify school exists and status is `0`.
- Query existing valid lead for student where status in `1,2,3,4`.
- If existing valid lead exists, throw `ServiceException("学生已有有效报名线索")`.
- Insert lead with status `1` and `apply_time = sysdate()`.
- Update student status to `1`.

- [ ] **Step 2: Implement status transitions**

Add service methods:

```java
int markPushed(Long leadId, String username);
int markEnrolled(Long leadId, String username);
int markInvalid(Long leadId, String username);
```

Rules:

- `markPushed`: status `1 -> 2`, set `push_time`.
- `markEnrolled`: status `1 or 2 -> 3`, set `enroll_time`, update student status `2`, generate commission if absent.
- `markInvalid`: any non-settled lead `-> 9`, update student status `9` only if no other valid lead exists.

- [ ] **Step 3: Implement commission generation**

In `markEnrolled`, call commission service:

```java
public int generateForLead(AdmLead lead, String username)
{
    AdmCommission existing = commissionMapper.selectAdmCommissionByLeadId(lead.getLeadId());
    if (existing != null)
    {
        return 0;
    }
    AdmSchool school = schoolMapper.selectAdmSchoolBySchoolId(lead.getSchoolId());
    AdmCommission commission = new AdmCommission();
    commission.setLeadId(lead.getLeadId());
    commission.setStudentId(lead.getStudentId());
    commission.setReferrerId(lead.getReferrerId());
    commission.setSchoolId(lead.getSchoolId());
    commission.setCommissionAmount(school.getCommissionAmount());
    commission.setCommissionStatus("0");
    commission.setCreateBy(username);
    return commissionMapper.insertAdmCommission(commission);
}
```

- [ ] **Step 4: Implement settlement**

Add `AdmCommissionService.settle(Long commissionId, String settleRemark, String username)`.

Rules:

- Only status `0` can become `1`.
- Set `settle_time`.
- Update corresponding lead status to `4`.

- [ ] **Step 5: Add admin controllers**

Lead endpoints:

```text
GET /admission/lead/list
GET /admission/lead/{leadId}
PUT /admission/lead/{leadId}/push
PUT /admission/lead/{leadId}/enroll
PUT /admission/lead/{leadId}/invalid
POST /admission/lead/export
```

Commission endpoints:

```text
GET /admission/commission/list
GET /admission/commission/{commissionId}
PUT /admission/commission/{commissionId}/settle
POST /admission/commission/export
```

- [ ] **Step 6: Compile and commit**

```bash
mvn -pl ruoyi-admin -am -DskipTests compile
git add ruoyi-admission ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission
git commit -m "feat: add admission lead and commission workflow"
```

---

## Task 6: Public H5 Backend APIs

**Files:**
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo/H5SchoolVo.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo/H5ReferrerStatsVo.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/SchoolRecommendBo.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/ReferrerLoginBo.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5AdmissionController.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5ReferrerController.java`
- Modify: `ruoyi-framework/src/main/java/com/ruoyi/framework/config/SecurityConfig.java`

- [ ] **Step 1: Add anonymous H5 endpoints**

Create public endpoints:

```text
POST /h5/admission/student/register
GET  /h5/admission/schools
GET  /h5/admission/schools/{schoolId}
POST /h5/admission/schools/recommend
POST /h5/admission/apply
POST /h5/referrer/login
GET  /h5/referrer/{referrerId}/stats
GET  /h5/referrer/{referrerId}/students
```

Use `@Anonymous` on controllers or methods where no admin token is required.

- [ ] **Step 2: Implement recommendation rule**

Initial scoring:

```text
+40 if school.scoreMin is null or student.examScore >= school.scoreMin
+20 if school.district equals student district
+15 if lodging matches lodging need
+15 if tuitionMax <= tuitionBudget
+10 if any active major direction equals preference major direction
```

Return sorted schools with `matchScore` and `matchText`.

- [ ] **Step 3: Configure security allowlist**

If `@Anonymous` is already honored by the framework, no security path edit is needed. If not, add `/h5/**` to anonymous request matchers in `SecurityConfig`.

- [ ] **Step 4: Compile and smoke test**

Run:

```bash
mvn -pl ruoyi-admin -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 5: Commit H5 backend APIs**

```bash
git add ruoyi-admission ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5 ruoyi-framework/src/main/java/com/ruoyi/framework/config/SecurityConfig.java
git commit -m "feat: add public admission h5 APIs"
```

---

## Task 7: Frontend Admin API Clients And CRUD Pages

**Files:**
- Create: `ruoyi-ui/src/api/admission/school.js`
- Create: `ruoyi-ui/src/api/admission/major.js`
- Create: `ruoyi-ui/src/api/admission/referrer.js`
- Create: `ruoyi-ui/src/api/admission/student.js`
- Create: `ruoyi-ui/src/api/admission/lead.js`
- Create: `ruoyi-ui/src/api/admission/commission.js`
- Create: `ruoyi-ui/src/views/admission/school/index.vue`
- Create: `ruoyi-ui/src/views/admission/major/index.vue`
- Create: `ruoyi-ui/src/views/admission/referrer/index.vue`
- Create: `ruoyi-ui/src/views/admission/student/index.vue`
- Create: `ruoyi-ui/src/views/admission/lead/index.vue`
- Create: `ruoyi-ui/src/views/admission/commission/index.vue`

- [ ] **Step 1: Add API clients**

Use existing RuoYi API style:

```js
import request from '@/utils/request'

export function listSchool(query) {
  return request({
    url: '/admission/school/list',
    method: 'get',
    params: query
  })
}

export function getSchool(schoolId) {
  return request({
    url: '/admission/school/' + schoolId,
    method: 'get'
  })
}

export function addSchool(data) {
  return request({
    url: '/admission/school',
    method: 'post',
    data: data
  })
}
```

Repeat for `major`、`referrer`、`student`、`lead`、`commission`, including workflow methods such as `pushLead`、`enrollLead`、`settleCommission`.

- [ ] **Step 2: Build admin CRUD pages using RuoYi layout**

Each admin page must follow this structure:

```vue
<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <!-- filters -->
    </el-form>
    <el-row :gutter="10" class="mb8">
      <!-- add/edit/delete/export buttons -->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>
    <el-table v-loading="loading" :data="list" @selection-change="handleSelectionChange">
      <!-- columns -->
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <!-- form -->
    </el-dialog>
  </div>
</template>
```

Do not apply the H5 light-3D style to admin pages.

- [ ] **Step 3: Add workflow buttons**

Lead list row actions:

```text
已报名: 推送 / 入学 / 无效
已推送: 入学 / 无效
已入学: 查看佣金
已结算: 查看
无效: 查看
```

Commission list row actions:

```text
待结算: 标记已结算
已结算: 查看
无效: 查看
```

- [ ] **Step 4: Build frontend**

Run:

```bash
cd ruoyi-ui
npm run build:prod
```

Expected: build completes without Vue template errors.

- [ ] **Step 5: Commit admin frontend**

```bash
git add ruoyi-ui/src/api/admission ruoyi-ui/src/views/admission
git commit -m "feat: add admission admin pages"
```

---

## Task 8: Student H5 Frontend

**Files:**
- Create: `ruoyi-ui/src/api/h5/admission.js`
- Create: `ruoyi-ui/src/assets/styles/admission-h5.scss`
- Create: `ruoyi-ui/src/views/h5/admission/student/register.vue`
- Create: `ruoyi-ui/src/views/h5/admission/student/schools.vue`
- Create: `ruoyi-ui/src/views/h5/admission/student/schoolDetail.vue`
- Create: `ruoyi-ui/src/views/h5/admission/student/success.vue`
- Modify: `ruoyi-ui/src/router/index.js`
- Modify: `ruoyi-ui/src/main.js`

- [ ] **Step 1: Add H5 API client**

```js
import request from '@/utils/request'

export function registerStudent(data) {
  return request({
    url: '/h5/admission/student/register',
    method: 'post',
    data,
    headers: { isToken: false }
  })
}

export function listH5Schools(query) {
  return request({
    url: '/h5/admission/schools',
    method: 'get',
    params: query,
    headers: { isToken: false }
  })
}
```

Add `getH5School`、`recommendSchools`、`applySchool`.

- [ ] **Step 2: Add scoped H5 styles**

Create `admission-h5.scss` with `.admission-h5` namespace:

```scss
.admission-h5 {
  min-height: 100vh;
  background: linear-gradient(180deg, #ecfeff 0%, #f8fafc 48%, #eef2ff 100%);
  color: #102033;
  .h5-card {
    background: #fff;
    border: 2px solid #c8e7ee;
    border-radius: 18px;
    box-shadow: 4px 4px 0 rgba(14, 116, 144, .12);
  }
  .h5-primary {
    min-height: 44px;
    border-radius: 16px;
    background: #f97316;
    color: #fff;
    font-weight: 700;
  }
}
```

Import it in `main.js`:

```js
import '@/assets/styles/admission-h5.scss'
```

- [ ] **Step 3: Add hidden student routes**

In `constantRoutes`, add:

```js
{
  path: '/h5/student/register',
  component: () => import('@/views/h5/admission/student/register'),
  hidden: true
}
```

Add routes for `/h5/student/schools`、`/h5/student/school/:schoolId`、`/h5/student/success`.

- [ ] **Step 4: Implement student pages**

Register page must read `promoCode` from query:

```js
created() {
  this.form.promoCode = this.$route.query.code
}
```

On success, store `studentId` in session storage and navigate to schools:

```js
sessionStorage.setItem('adm_student_id', response.data.studentId)
this.$router.push('/h5/student/schools')
```

- [ ] **Step 5: Verify mobile rendering**

Run dev server:

```bash
cd ruoyi-ui
npm run dev
```

Open `/h5/student/register?code=RTEST001` at 375px width and verify:

- No horizontal scroll.
- Primary buttons are at least 44px high.
- Registration form fields match the design.
- School list and school detail match V2 prototype direction.

- [ ] **Step 6: Commit student H5**

```bash
git add ruoyi-ui/src/api/h5 ruoyi-ui/src/assets/styles/admission-h5.scss ruoyi-ui/src/views/h5 ruoyi-ui/src/router/index.js ruoyi-ui/src/main.js
git commit -m "feat: add student admission h5 flow"
```

---

## Task 9: Referrer H5 Frontend

**Files:**
- Modify: `ruoyi-ui/src/api/h5/admission.js`
- Create: `ruoyi-ui/src/views/h5/admission/referrer/login.vue`
- Create: `ruoyi-ui/src/views/h5/admission/referrer/dashboard.vue`
- Create: `ruoyi-ui/src/views/h5/admission/referrer/promo.vue`
- Create: `ruoyi-ui/src/views/h5/admission/referrer/students.vue`
- Modify: `ruoyi-ui/src/router/index.js`

- [ ] **Step 1: Add referrer API methods**

```js
export function loginReferrer(data) {
  return request({
    url: '/h5/referrer/login',
    method: 'post',
    data,
    headers: { isToken: false }
  })
}

export function getReferrerStats(referrerId) {
  return request({
    url: '/h5/referrer/' + referrerId + '/stats',
    method: 'get',
    headers: { isToken: false }
  })
}
```

Add `listReferrerStudents`.

- [ ] **Step 2: Add hidden referrer routes**

Add:

```js
{
  path: '/h5/referrer/login',
  component: () => import('@/views/h5/admission/referrer/login'),
  hidden: true
}
```

Add routes for dashboard, promo, and students.

- [ ] **Step 3: Implement dashboard**

Dashboard cards:

```text
推广学生
已报名
已入学
预计佣金
待结算
已结算
```

Use `admission-h5.scss` cards and keep the page read-only.

- [ ] **Step 4: Implement promo page**

Show:

```text
推广链接: `${origin}/h5/student/register?code=${promoCode}`
二维码展示: render a bordered QR-style container with the current推广码 and推广链接文本. Do not add a QR dependency in this MVP task; real QR generation is outside this implementation plan.
```

- [ ] **Step 5: Verify mobile rendering**

Open `/h5/referrer/login` at 375px width and verify:

- Dashboard card layout is readable.
- Promo link is copyable.
- Student list masks phone/name where appropriate.

- [ ] **Step 6: Commit referrer H5**

```bash
git add ruoyi-ui/src/api/h5/admission.js ruoyi-ui/src/views/h5/admission/referrer ruoyi-ui/src/router/index.js
git commit -m "feat: add referrer h5 dashboard"
```

---

## Task 10: Integration, Permissions, And Acceptance

**Files:**
- Review: `sql/admission_20260524.sql`
- Review: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmLeadServiceImpl.java`
- Review: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmCommissionServiceImpl.java`
- Review: `ruoyi-ui/src/views/h5/admission/student/register.vue`
- Review: `ruoyi-ui/src/views/h5/admission/referrer/dashboard.vue`
- Review: `ruoyi-ui/src/views/admission/lead/index.vue`
- Review: `ruoyi-ui/src/views/admission/commission/index.vue`
- Create: `docs/admission-acceptance-checklist.md`

- [ ] **Step 1: Create acceptance checklist**

Create `docs/admission-acceptance-checklist.md`:

```markdown
# 招生平台一期验收清单

- [ ] 管理员可维护学校和专业。
- [ ] 管理员可创建介绍人并获得推广码。
- [ ] 学生通过推广码注册后绑定对应介绍人。
- [ ] 同手机号通过另一个推广码注册不会改绑。
- [ ] 管理员可修改学生绑定介绍人。
- [ ] 学生可浏览学校并提交一个学校报名。
- [ ] 学生已有有效报名线索时不能重复报名。
- [ ] 管理员可将线索标记为已推送。
- [ ] 管理员可将线索标记为已入学并生成待结算佣金。
- [ ] 管理员可将佣金标记为已结算。
- [ ] 介绍人端统计随报名、入学、结算变化。
- [ ] 停用学校不出现在学生端。
- [ ] 停用介绍人推广码不可绑定新学生。
```

- [ ] **Step 2: Run backend compile**

```bash
mvn -pl ruoyi-admin -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 3: Run frontend build**

```bash
cd ruoyi-ui
npm run build:prod
```

Expected: production build completes.

- [ ] **Step 4: Manual browser QA**

Start backend and frontend, then verify:

```text
Admin:
- /admission/school list loads
- /admission/lead workflow buttons call correct APIs
- /admission/commission settlement works

Student H5:
- /h5/student/register?code=<promoCode> renders mobile UI
- registration leads to school list
- school detail can submit application

Referrer H5:
- /h5/referrer/login renders mobile UI
- dashboard shows stats
- promo page shows link
```

- [ ] **Step 5: Final commit**

```bash
git add .
git commit -m "chore: verify admission platform mvp"
```

---

## Self-Review Notes

- Spec coverage: all confirmed MVP areas are mapped to tasks: binding, school/major library, application lead workflow, commission ledger, student H5, referrer H5, RuoYi-style admin.
- UI coverage: Task 8 and Task 9 apply the H5 visual direction; Task 7 keeps admin pages aligned with RuoYi components.
- Deliberate deferrals: school portal, mini program, online payment, multi-level commission, settlement batches, and full assessment system remain out of scope.
