# Student H5 Account App Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Upgrade the independent `ruoyi-h5` student side from a one-time registration flow into a complete mobile H5 student account app with login, password reset, profile editing, referrer binding, favorites, and authenticated school application.

**Architecture:** Keep students out of RuoYi `sys_user`; extend `adm_student` as the student account record. Implement H5 student tokens separately from admin tokens and validate them manually in H5 student controllers so Spring Security remains isolated from the admin authentication model. Reuse existing admission services and RuoYi admin styles, while adding a mobile-first student UI inside `ruoyi-h5`.

**Tech Stack:** RuoYi-Vue, Spring Boot 4, MyBatis XML, RedisCache, BCrypt password hashing, Vue 2, Vue Router hash mode, Element UI, Sass.

---

## Current Context

- Worktree: `D:\赣州职专\gzzz\.worktrees\admission-platform-mvp`
- Branch: `codex/admission-platform-mvp`
- Design spec: `docs/superpowers/specs/2026-05-24-student-h5-account-app-design.md`
- Existing H5 project: `ruoyi-h5`
- Existing admin project: `ruoyi-ui`
- Existing admission backend module: `ruoyi-admission`
- Existing H5 controllers:
  - `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5AdmissionController.java`
  - `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5ReferrerController.java`
- Keep these unrelated local files untouched unless the user explicitly asks:
  - `ruoyi-admin/src/main/resources/application-druid.yml`
  - `sql/admission_test_data_20260524.sql`
  - `ruoyi-h5/package-lock.json`

## File Structure

### Backend Admission Module

Create:

- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmStudentFavorite.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/StudentLoginBo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/StudentResetPasswordBo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/StudentProfileBo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/StudentBindReferrerBo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo/H5StudentLoginVo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo/H5StudentHomeVo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo/H5StudentProfileVo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo/H5StudentLeadVo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo/H5ReferrerBriefVo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmStudentFavoriteMapper.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmStudentFavoriteService.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmStudentFavoriteServiceImpl.java`
- `ruoyi-admission/src/main/resources/mapper/admission/AdmStudentFavoriteMapper.xml`
- `ruoyi-admission/src/test/java/com/ruoyi/admission/service/impl/AdmStudentServiceImplTest.java`
- `ruoyi-admission/src/test/java/com/ruoyi/admission/service/impl/AdmStudentFavoriteServiceImplTest.java`

Modify:

- `ruoyi-admission/pom.xml`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmStudent.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/StudentRegisterBo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/ApplySchoolBo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo/H5StudentVo.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmStudentMapper.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmLeadMapper.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmReferrerMapper.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmStudentService.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmLeadService.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmReferrerService.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmStudentServiceImpl.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmLeadServiceImpl.java`
- `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmReferrerServiceImpl.java`
- `ruoyi-admission/src/main/resources/mapper/admission/AdmStudentMapper.xml`
- `ruoyi-admission/src/main/resources/mapper/admission/AdmLeadMapper.xml`
- `ruoyi-admission/src/main/resources/mapper/admission/AdmReferrerMapper.xml`
- `sql/admission_20260524.sql`

### Backend H5 Controllers And Token Service

Create:

- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5StudentAuthController.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5StudentController.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/service/H5StudentTokenService.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/domain/H5StudentLoginUser.java`

Modify:

- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5AdmissionController.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5ReferrerController.java`

### Admin UI

Modify:

- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/AdmStudentController.java`
- `ruoyi-ui/src/api/admission/student.js`
- `ruoyi-ui/src/views/admission/student/index.vue`

### H5 Frontend

Create:

- `ruoyi-h5/src/utils/auth.js`
- `ruoyi-h5/src/api/studentAuth.js`
- `ruoyi-h5/src/api/student.js`
- `ruoyi-h5/src/components/StudentBottomNav.vue`
- `ruoyi-h5/src/components/StudentAppHeader.vue`
- `ruoyi-h5/src/components/SchoolCard.vue`
- `ruoyi-h5/src/components/FavoriteButton.vue`
- `ruoyi-h5/src/components/EmptyState.vue`
- `ruoyi-h5/src/views/student/login.vue`
- `ruoyi-h5/src/views/student/forgotPassword.vue`
- `ruoyi-h5/src/views/student/home.vue`
- `ruoyi-h5/src/views/student/profile.vue`
- `ruoyi-h5/src/views/student/favorites.vue`
- `ruoyi-h5/src/views/student/lead.vue`
- `ruoyi-h5/src/views/student/bindReferrer.vue`

Modify:

- `ruoyi-h5/src/utils/request.js`
- `ruoyi-h5/src/api/admission.js`
- `ruoyi-h5/src/router/index.js`
- `ruoyi-h5/src/views/student/register.vue`
- `ruoyi-h5/src/views/student/schools.vue`
- `ruoyi-h5/src/views/student/schoolDetail.vue`
- `ruoyi-h5/src/views/student/success.vue`
- `ruoyi-h5/src/assets/styles/admission-h5.scss`
- `ruoyi-h5/src/App.vue`

### Documentation

Modify:

- `docs/admission-h5-startup.md`
- `docs/admission-acceptance-checklist.md`

---

## Implementation Tasks

### Task 1: Database, Domain Fields, And Mapper Foundation

**Files:**

- Modify: `sql/admission_20260524.sql`
- Create: `sql/admission_h5_student_upgrade_20260524.sql`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmStudent.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/StudentRegisterBo.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmStudentFavorite.java`
- Create: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmStudentFavoriteMapper.java`
- Create: `ruoyi-admission/src/main/resources/mapper/admission/AdmStudentFavoriteMapper.xml`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmStudentMapper.java`
- Modify: `ruoyi-admission/src/main/resources/mapper/admission/AdmStudentMapper.xml`
- Modify: `ruoyi-admission/pom.xml`

- [ ] **Step 1: Add test dependencies**

Add this dependency to `ruoyi-admission/pom.xml` under `<dependencies>` so the next tasks can add service tests:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

Run:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admission -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 2: Extend student SQL**

In `sql/admission_20260524.sql`, extend `adm_student`:

```sql
  password_hash varchar(255) default null comment '学生端密码哈希',
  login_status char(1) default '0' comment '学生端登录状态（0正常 1禁用）',
  last_login_time datetime default null comment '最后登录时间',
  pwd_update_time datetime default null comment '密码更新时间',
```

Place these fields after `register_source`.

Add these indexes:

```sql
  key idx_adm_student_login_status (login_status)
```

Add the new table after `adm_recommend_preference` and before `adm_lead`:

```sql
create table if not exists adm_student_favorite (
  favorite_id bigint(20) not null auto_increment comment '收藏ID',
  student_id bigint(20) not null comment '学生ID',
  school_id bigint(20) not null comment '学校ID',
  create_time datetime comment '收藏时间',
  primary key (favorite_id),
  unique key uk_adm_student_favorite (student_id, school_id),
  key idx_adm_favorite_student (student_id),
  key idx_adm_favorite_school (school_id)
) engine=innodb auto_increment=100 comment='学生收藏学校表';
```

For existing databases, create `sql/admission_h5_student_upgrade_20260524.sql` with safe column checks:

```sql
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

create table if not exists adm_student_favorite (
  favorite_id bigint(20) not null auto_increment comment '收藏ID',
  student_id bigint(20) not null comment '学生ID',
  school_id bigint(20) not null comment '学校ID',
  create_time datetime comment '收藏时间',
  primary key (favorite_id),
  unique key uk_adm_student_favorite (student_id, school_id),
  key idx_adm_favorite_student (student_id),
  key idx_adm_favorite_school (school_id)
) engine=innodb auto_increment=100 comment='学生收藏学校表';
```

- [ ] **Step 3: Extend `AdmStudent`**

Add fields, getters, setters, and `toString()` entries:

```java
/** 学生端密码哈希 */
private String passwordHash;

/** 学生端登录状态（0正常 1禁用） */
@Excel(name = "登录状态", readConverterExp = "0=正常,1=禁用")
private String loginStatus;

/** 最后登录时间 */
@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
@Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
private Date lastLoginTime;

/** 密码更新时间 */
@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
private Date pwdUpdateTime;
```

Import:

```java
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
```

- [ ] **Step 4: Extend registration BO**

Add password to `StudentRegisterBo`:

```java
private String password;

public String getPassword()
{
    return password;
}

public void setPassword(String password)
{
    this.password = password;
}
```

Keep existing fields unchanged.

- [ ] **Step 5: Add favorite domain and mapper interface**

Create `AdmStudentFavorite.java`:

```java
package com.ruoyi.admission.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class AdmStudentFavorite extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long favoriteId;
    private Long studentId;
    private Long schoolId;

    public Long getFavoriteId() { return favoriteId; }
    public void setFavoriteId(Long favoriteId) { this.favoriteId = favoriteId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getSchoolId() { return schoolId; }
    public void setSchoolId(Long schoolId) { this.schoolId = schoolId; }
}
```

Create `AdmStudentFavoriteMapper.java`:

```java
package com.ruoyi.admission.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.admission.domain.AdmSchool;
import com.ruoyi.admission.domain.AdmStudentFavorite;

public interface AdmStudentFavoriteMapper
{
    AdmStudentFavorite selectByStudentIdAndSchoolId(@Param("studentId") Long studentId, @Param("schoolId") Long schoolId);

    List<AdmSchool> selectFavoriteSchoolsByStudentId(Long studentId);

    int insertAdmStudentFavorite(AdmStudentFavorite favorite);

    int deleteByStudentIdAndSchoolId(@Param("studentId") Long studentId, @Param("schoolId") Long schoolId);

    int countByStudentId(Long studentId);
}
```

- [ ] **Step 6: Add favorite mapper XML**

Create `AdmStudentFavoriteMapper.xml`:

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper
PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
"http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.ruoyi.admission.mapper.AdmStudentFavoriteMapper">

    <resultMap type="AdmStudentFavorite" id="AdmStudentFavoriteResult">
        <id property="favoriteId" column="favorite_id" />
        <result property="studentId" column="student_id" />
        <result property="schoolId" column="school_id" />
        <result property="createTime" column="create_time" />
    </resultMap>

    <select id="selectByStudentIdAndSchoolId" resultMap="AdmStudentFavoriteResult">
        select favorite_id, student_id, school_id, create_time
        from adm_student_favorite
        where student_id = #{studentId} and school_id = #{schoolId}
        limit 1
    </select>

    <select id="selectFavoriteSchoolsByStudentId" resultMap="com.ruoyi.admission.mapper.AdmSchoolMapper.AdmSchoolResult">
        select s.*
        from adm_student_favorite f
        inner join adm_school s on s.school_id = f.school_id
        where f.student_id = #{studentId}
          and s.status = '0'
        order by f.create_time desc
    </select>

    <insert id="insertAdmStudentFavorite" parameterType="AdmStudentFavorite" useGeneratedKeys="true" keyProperty="favoriteId">
        insert into adm_student_favorite (student_id, school_id, create_time)
        values (#{studentId}, #{schoolId}, sysdate())
    </insert>

    <delete id="deleteByStudentIdAndSchoolId">
        delete from adm_student_favorite
        where student_id = #{studentId} and school_id = #{schoolId}
    </delete>

    <select id="countByStudentId" resultType="int">
        select count(1)
        from adm_student_favorite
        where student_id = #{studentId}
    </select>
</mapper>
```

- [ ] **Step 7: Update student mapper**

Add new result fields and SQL columns to `AdmStudentMapper.xml`:

```xml
<result property="passwordHash" column="password_hash" />
<result property="loginStatus" column="login_status" />
<result property="lastLoginTime" column="last_login_time" />
<result property="pwdUpdateTime" column="pwd_update_time" />
```

Add columns to `selectAdmStudentVo`:

```sql
password_hash, login_status, last_login_time, pwd_update_time
```

Add insert/update support:

```xml
<if test="passwordHash != null and passwordHash != ''">password_hash,</if>
<if test="loginStatus != null and loginStatus != ''">login_status,</if>
<if test="lastLoginTime != null">last_login_time,</if>
<if test="pwdUpdateTime != null">pwd_update_time,</if>
```

Add mapper interface methods:

```java
int updateStudentPassword(@Param("studentId") Long studentId, @Param("passwordHash") String passwordHash);

int updateStudentLoginInfo(@Param("studentId") Long studentId);

int updateStudentLoginStatus(@Param("studentId") Long studentId, @Param("loginStatus") String loginStatus, @Param("updateBy") String updateBy);
```

Add matching XML:

```xml
<update id="updateStudentPassword">
    update adm_student
    set password_hash = #{passwordHash},
        pwd_update_time = sysdate(),
        update_time = sysdate()
    where student_id = #{studentId}
</update>

<update id="updateStudentLoginInfo">
    update adm_student
    set last_login_time = sysdate(),
        update_time = sysdate()
    where student_id = #{studentId}
</update>

<update id="updateStudentLoginStatus">
    update adm_student
    set login_status = #{loginStatus},
        update_by = #{updateBy},
        update_time = sysdate()
    where student_id = #{studentId}
</update>
```

- [ ] **Step 8: Verify compile**

Run:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admission -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 9: Commit**

```powershell
git add ruoyi-admission/pom.xml ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmStudent.java ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/StudentRegisterBo.java ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmStudentFavorite.java ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmStudentMapper.java ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmStudentFavoriteMapper.java ruoyi-admission/src/main/resources/mapper/admission/AdmStudentMapper.xml ruoyi-admission/src/main/resources/mapper/admission/AdmStudentFavoriteMapper.xml sql/admission_20260524.sql sql/admission_h5_student_upgrade_20260524.sql
git commit -m "feat: add student account data model"
```

Expected: commit succeeds and unrelated local files remain unstaged.

### Task 2: Student Account Business Services

**Files:**

- Create/modify BO and VO files listed in the file structure.
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmStudentService.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmStudentServiceImpl.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmReferrerService.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmReferrerServiceImpl.java`
- Modify: `ruoyi-admission/src/main/resources/mapper/admission/AdmReferrerMapper.xml`
- Test: `ruoyi-admission/src/test/java/com/ruoyi/admission/service/impl/AdmStudentServiceImplTest.java`

- [ ] **Step 1: Write failing service tests**

Create `AdmStudentServiceImplTest.java` with Mockito tests for the confirmed business rules:

```java
package com.ruoyi.admission.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.admission.domain.AdmReferrer;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.admission.domain.bo.StudentBindReferrerBo;
import com.ruoyi.admission.domain.bo.StudentLoginBo;
import com.ruoyi.admission.domain.bo.StudentRegisterBo;
import com.ruoyi.admission.mapper.AdmReferrerMapper;
import com.ruoyi.admission.mapper.AdmStudentMapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;

@ExtendWith(MockitoExtension.class)
class AdmStudentServiceImplTest
{
    @Mock
    private AdmStudentMapper admStudentMapper;

    @Mock
    private AdmReferrerMapper admReferrerMapper;

    @InjectMocks
    private AdmStudentServiceImpl service;

    private AdmReferrer normalReferrer;

    @BeforeEach
    void setUp()
    {
        normalReferrer = new AdmReferrer();
        normalReferrer.setReferrerId(200L);
        normalReferrer.setReferrerName("测试介绍人");
        normalReferrer.setPromoCode("GZTEST001");
        normalReferrer.setStatus("0");
    }

    @Test
    void registerStudentAllowsEmptyPromoCodeAndStoresPasswordHash()
    {
        StudentRegisterBo bo = new StudentRegisterBo();
        bo.setPhone("13870000001");
        bo.setPassword("abc12345");
        bo.setStudentName("张三");
        bo.setExamScore(360);
        bo.setDistrict("章贡区");

        when(admStudentMapper.selectAdmStudentByPhone("13870000001")).thenReturn(null);
        when(admStudentMapper.insertAdmStudent(any(AdmStudent.class))).thenAnswer(invocation -> {
            AdmStudent student = invocation.getArgument(0);
            student.setStudentId(100L);
            return 1;
        });

        AdmStudent result = service.registerStudent(bo);

        assertEquals(100L, result.getStudentId());
        assertNull(result.getReferrerId());
        assertEquals("0", result.getLoginStatus());
        assertTrue(SecurityUtils.matchesPassword("abc12345", result.getPasswordHash()));
    }

    @Test
    void registerStudentRejectsDuplicatePhone()
    {
        StudentRegisterBo bo = new StudentRegisterBo();
        bo.setPhone("13870000001");
        bo.setPassword("abc12345");

        AdmStudent existing = new AdmStudent();
        existing.setStudentId(100L);
        when(admStudentMapper.selectAdmStudentByPhone("13870000001")).thenReturn(existing);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.registerStudent(bo));
        assertEquals("手机号已注册，请直接登录", ex.getMessage());
        verify(admStudentMapper, never()).insertAdmStudent(any());
    }

    @Test
    void loginRejectsWrongPassword()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        student.setPhone("13870000001");
        student.setPasswordHash(SecurityUtils.encryptPassword("right-password"));
        student.setLoginStatus("0");
        student.setStudentStatus("0");
        when(admStudentMapper.selectAdmStudentByPhone("13870000001")).thenReturn(student);

        StudentLoginBo bo = new StudentLoginBo();
        bo.setPhone("13870000001");
        bo.setPassword("wrong-password");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.loginStudent(bo));
        assertEquals("手机号或密码错误", ex.getMessage());
    }

    @Test
    void bindReferrerOnlyWhenStudentHasNoReferrer()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        student.setReferrerId(null);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);
        when(admReferrerMapper.selectAdmReferrerByPromoCode("GZTEST001")).thenReturn(normalReferrer);
        when(admStudentMapper.updateStudentReferrer(100L, 200L, "h5_student")).thenReturn(1);

        StudentBindReferrerBo bo = new StudentBindReferrerBo();
        bo.setPromoCode("GZTEST001");
        AdmStudent result = service.bindReferrer(100L, bo);

        assertEquals(200L, result.getReferrerId());
    }

    @Test
    void bindReferrerRejectsAlreadyBoundStudent()
    {
        AdmStudent student = new AdmStudent();
        student.setStudentId(100L);
        student.setReferrerId(201L);
        when(admStudentMapper.selectAdmStudentByStudentId(100L)).thenReturn(student);

        StudentBindReferrerBo bo = new StudentBindReferrerBo();
        bo.setPromoCode("GZTEST001");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.bindReferrer(100L, bo));
        assertEquals("学生已绑定推荐人", ex.getMessage());
    }
}
```

- [ ] **Step 2: Run tests and confirm failure**

Run:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admission -Dtest=AdmStudentServiceImplTest test
```

Expected: FAIL because methods and BO classes are not implemented yet.

- [ ] **Step 3: Add BO classes**

Create exact BO fields:

```java
// StudentLoginBo.java
private String phone;
private String password;
```

```java
// StudentResetPasswordBo.java
private String phone;
private String code;
private String password;
```

```java
// StudentProfileBo.java
private String studentName;
private Integer examScore;
private String district;
private String graduateSchool;
private String parentPhone;
```

```java
// StudentBindReferrerBo.java
private String promoCode;
```

Each class must have standard getters and setters matching existing BO style.

- [ ] **Step 4: Add VO classes**

Create VOs with standard getters and setters:

```java
// H5StudentLoginVo.java
private String token;
private H5StudentProfileVo student;
```

```java
// H5StudentProfileVo.java
private Long studentId;
private String studentName;
private String phoneMasked;
private Integer examScore;
private String district;
private String graduateSchool;
private String parentPhone;
private Long referrerId;
private String referrerName;
private String studentStatus;
private String loginStatus;
```

```java
// H5StudentHomeVo.java
private H5StudentProfileVo student;
private H5StudentLeadVo lead;
private Integer favoriteCount;
private java.util.List<H5SchoolVo> recommendSchools;
```

```java
// H5StudentLeadVo.java
private Long leadId;
private Long schoolId;
private String schoolName;
private String leadStatus;
private java.util.Date applyTime;
```

```java
// H5ReferrerBriefVo.java
private Long referrerId;
private String referrerName;
private String promoCode;
```

- [ ] **Step 5: Extend student service interface**

Add to `IAdmStudentService`:

```java
AdmStudent registerStudent(StudentRegisterBo bo);

AdmStudent loginStudent(StudentLoginBo bo);

AdmStudent updateStudentProfile(Long studentId, StudentProfileBo bo);

AdmStudent bindReferrer(Long studentId, StudentBindReferrerBo bo);

int resetStudentPassword(StudentResetPasswordBo bo);

int resetStudentPasswordByAdmin(Long studentId, String password, String username);

int changeLoginStatus(Long studentId, String loginStatus, String username);
```

Keep `registerByPromoCode(StudentRegisterBo bo)` temporarily as a compatibility wrapper that delegates to `registerStudent(bo)`.

- [ ] **Step 6: Implement validation helpers**

Add private helpers to `AdmStudentServiceImpl`:

```java
private void validateRegisterBo(StudentRegisterBo bo)
{
    if (bo == null)
    {
        throw new ServiceException("注册信息不能为空");
    }
    if (StringUtils.isBlank(bo.getPhone()))
    {
        throw new ServiceException("手机号不能为空");
    }
    if (StringUtils.isBlank(bo.getPassword()))
    {
        throw new ServiceException("密码不能为空");
    }
    if (StringUtils.isBlank(bo.getStudentName()))
    {
        throw new ServiceException("学生姓名不能为空");
    }
    if (bo.getExamScore() == null)
    {
        throw new ServiceException("中考分数不能为空");
    }
    if (StringUtils.isBlank(bo.getDistrict()))
    {
        throw new ServiceException("所在区县不能为空");
    }
}

private AdmStudent requireStudent(Long studentId)
{
    AdmStudent student = admStudentMapper.selectAdmStudentByStudentId(studentId);
    if (student == null)
    {
        throw new ServiceException("学生不存在");
    }
    return student;
}
```

Import `org.apache.commons.lang3.StringUtils` and `com.ruoyi.common.utils.SecurityUtils`.

- [ ] **Step 7: Implement register and login**

Implement:

```java
@Override
public AdmStudent registerStudent(StudentRegisterBo bo)
{
    validateRegisterBo(bo);
    AdmStudent existing = admStudentMapper.selectAdmStudentByPhone(bo.getPhone());
    if (existing != null)
    {
        throw new ServiceException("手机号已注册，请直接登录");
    }

    AdmStudent student = new AdmStudent();
    student.setStudentName(bo.getStudentName());
    student.setPhone(bo.getPhone());
    student.setPasswordHash(SecurityUtils.encryptPassword(bo.getPassword()));
    student.setExamScore(bo.getExamScore());
    student.setDistrict(bo.getDistrict());
    student.setGraduateSchool(bo.getGraduateSchool());
    student.setParentPhone(bo.getParentPhone());
    student.setStudentStatus("0");
    student.setLoginStatus("0");
    student.setRegisterSource("h5");

    if (StringUtils.isNotBlank(bo.getPromoCode()))
    {
        AdmReferrer referrer = admReferrerMapper.selectAdmReferrerByPromoCode(bo.getPromoCode());
        if (referrer == null || "1".equals(referrer.getStatus()))
        {
            throw new ServiceException("推广链接不可用");
        }
        student.setReferrerId(referrer.getReferrerId());
    }

    admStudentMapper.insertAdmStudent(student);
    return student;
}

@Override
public AdmStudent loginStudent(StudentLoginBo bo)
{
    if (bo == null || StringUtils.isBlank(bo.getPhone()) || StringUtils.isBlank(bo.getPassword()))
    {
        throw new ServiceException("手机号和密码不能为空");
    }
    AdmStudent student = admStudentMapper.selectAdmStudentByPhone(bo.getPhone());
    if (student == null || StringUtils.isBlank(student.getPasswordHash())
            || !SecurityUtils.matchesPassword(bo.getPassword(), student.getPasswordHash()))
    {
        throw new ServiceException("手机号或密码错误");
    }
    if ("1".equals(student.getLoginStatus()))
    {
        throw new ServiceException("账号已被禁用");
    }
    if ("9".equals(student.getStudentStatus()))
    {
        throw new ServiceException("学生状态无效");
    }
    admStudentMapper.updateStudentLoginInfo(student.getStudentId());
    return student;
}
```

- [ ] **Step 8: Implement profile, bind, reset, and admin status methods**

Implement methods exactly matching interface signatures:

```java
@Override
public AdmStudent updateStudentProfile(Long studentId, StudentProfileBo bo)
{
    AdmStudent student = requireStudent(studentId);
    AdmStudent update = new AdmStudent();
    update.setStudentId(student.getStudentId());
    update.setStudentName(bo.getStudentName());
    update.setExamScore(bo.getExamScore());
    update.setDistrict(bo.getDistrict());
    update.setGraduateSchool(bo.getGraduateSchool());
    update.setParentPhone(bo.getParentPhone());
    admStudentMapper.updateAdmStudent(update);
    return admStudentMapper.selectAdmStudentByStudentId(studentId);
}

@Override
public AdmStudent bindReferrer(Long studentId, StudentBindReferrerBo bo)
{
    AdmStudent student = requireStudent(studentId);
    if (student.getReferrerId() != null)
    {
        throw new ServiceException("学生已绑定推荐人");
    }
    if (bo == null || StringUtils.isBlank(bo.getPromoCode()))
    {
        throw new ServiceException("推广码不能为空");
    }
    AdmReferrer referrer = admReferrerMapper.selectAdmReferrerByPromoCode(bo.getPromoCode());
    if (referrer == null || "1".equals(referrer.getStatus()))
    {
        throw new ServiceException("推广链接不可用");
    }
    admStudentMapper.updateStudentReferrer(studentId, referrer.getReferrerId(), "h5_student");
    student.setReferrerId(referrer.getReferrerId());
    return student;
}

@Override
public int resetStudentPassword(StudentResetPasswordBo bo)
{
    if (bo == null || StringUtils.isBlank(bo.getPhone()) || StringUtils.isBlank(bo.getPassword()))
    {
        throw new ServiceException("手机号和新密码不能为空");
    }
    AdmStudent student = admStudentMapper.selectAdmStudentByPhone(bo.getPhone());
    if (student == null)
    {
        throw new ServiceException("学生不存在");
    }
    return admStudentMapper.updateStudentPassword(student.getStudentId(), SecurityUtils.encryptPassword(bo.getPassword()));
}

@Override
public int resetStudentPasswordByAdmin(Long studentId, String password, String username)
{
    AdmStudent student = requireStudent(studentId);
    return admStudentMapper.updateStudentPassword(student.getStudentId(), SecurityUtils.encryptPassword(password));
}

@Override
public int changeLoginStatus(Long studentId, String loginStatus, String username)
{
    requireStudent(studentId);
    if (!"0".equals(loginStatus) && !"1".equals(loginStatus))
    {
        throw new ServiceException("登录状态不正确");
    }
    return admStudentMapper.updateStudentLoginStatus(studentId, loginStatus, username);
}
```

- [ ] **Step 9: Add referrer brief service**

Add to `IAdmReferrerService`:

```java
AdmReferrer selectAdmReferrerByPromoCode(String promoCode);
```

Implement in `AdmReferrerServiceImpl` by delegating to mapper:

```java
@Override
public AdmReferrer selectAdmReferrerByPromoCode(String promoCode)
{
    return admReferrerMapper.selectAdmReferrerByPromoCode(promoCode);
}
```

Mapper method already exists in current code. If XML does not expose all required fields, ensure it returns `referrer_id`, `referrer_name`, `phone`, `promo_code`, and `status`.

- [ ] **Step 10: Run tests**

Run:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admission -Dtest=AdmStudentServiceImplTest test
```

Expected: PASS.

- [ ] **Step 11: Run compile**

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admin -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 12: Commit**

```powershell
git add ruoyi-admission/pom.xml ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo ruoyi-admission/src/main/java/com/ruoyi/admission/domain/vo ruoyi-admission/src/main/java/com/ruoyi/admission/service ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl ruoyi-admission/src/main/resources/mapper/admission/AdmReferrerMapper.xml ruoyi-admission/src/test/java/com/ruoyi/admission/service/impl/AdmStudentServiceImplTest.java
git commit -m "feat: add h5 student account service"
```

### Task 3: H5 Student Token Service And Auth Controllers

**Files:**

- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/domain/H5StudentLoginUser.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/service/H5StudentTokenService.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5StudentAuthController.java`
- Modify: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5ReferrerController.java`

- [ ] **Step 1: Add student token DTO**

Create:

```java
package com.ruoyi.web.domain;

import java.io.Serializable;

public class H5StudentLoginUser implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Long studentId;
    private String phone;
    private String token;
    private Long loginTime;
    private Long expireTime;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getLoginTime() { return loginTime; }
    public void setLoginTime(Long loginTime) { this.loginTime = loginTime; }
    public Long getExpireTime() { return expireTime; }
    public void setExpireTime(Long expireTime) { this.expireTime = expireTime; }
}
```

- [ ] **Step 2: Add token service**

Create `H5StudentTokenService.java`. Use the same token header and secret properties as RuoYi, but store Redis data under `h5_student_tokens:` to keep it separate from admin login users.

Essential methods:

```java
@Component
public class H5StudentTokenService
{
    private static final String H5_STUDENT_TOKEN_KEY = "h5_student_tokens:";
    private static final String STUDENT_LOGIN_KEY = "h5_student_key";
    private static final long MILLIS_MINUTE = 60 * 1000L;

    @Value("${token.header}")
    private String header;

    @Value("${token.secret}")
    private String secret;

    @Value("${token.expireTime}")
    private int expireTime;

    @Autowired
    private RedisCache redisCache;

    public String createToken(AdmStudent student)
    {
        String uuid = IdUtils.fastUUID();
        H5StudentLoginUser loginUser = new H5StudentLoginUser();
        loginUser.setStudentId(student.getStudentId());
        loginUser.setPhone(student.getPhone());
        loginUser.setToken(uuid);
        refreshToken(loginUser);

        Map<String, Object> claims = new HashMap<>();
        claims.put(STUDENT_LOGIN_KEY, uuid);
        claims.put("studentId", student.getStudentId());
        return Jwts.builder().setClaims(claims).signWith(SignatureAlgorithm.HS512, secret).compact();
    }

    public H5StudentLoginUser getLoginUser(HttpServletRequest request)
    {
        String token = getToken(request);
        if (StringUtils.isBlank(token))
        {
            return null;
        }
        Claims claims = Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
        String uuid = (String) claims.get(STUDENT_LOGIN_KEY);
        if (StringUtils.isBlank(uuid))
        {
            return null;
        }
        H5StudentLoginUser loginUser = redisCache.getCacheObject(H5_STUDENT_TOKEN_KEY + uuid);
        if (loginUser != null)
        {
            refreshToken(loginUser);
        }
        return loginUser;
    }

    public Long requireStudentId(HttpServletRequest request)
    {
        H5StudentLoginUser loginUser = getLoginUser(request);
        if (loginUser == null || loginUser.getStudentId() == null)
        {
            throw new ServiceException("学生登录已过期，请重新登录", HttpStatus.UNAUTHORIZED);
        }
        return loginUser.getStudentId();
    }

    public void logout(HttpServletRequest request)
    {
        H5StudentLoginUser loginUser = getLoginUser(request);
        if (loginUser != null)
        {
            redisCache.deleteObject(H5_STUDENT_TOKEN_KEY + loginUser.getToken());
        }
    }
}
```

Add these helpers in the same class:

```java
private void refreshToken(H5StudentLoginUser loginUser)
{
    long loginTime = System.currentTimeMillis();
    loginUser.setLoginTime(loginTime);
    loginUser.setExpireTime(loginTime + expireTime * MILLIS_MINUTE);
    redisCache.setCacheObject(H5_STUDENT_TOKEN_KEY + loginUser.getToken(), loginUser, expireTime, TimeUnit.MINUTES);
}

private String getToken(HttpServletRequest request)
{
    String token = request.getHeader(header);
    if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX))
    {
        token = token.replace(Constants.TOKEN_PREFIX, "");
    }
    return token;
}
```

Required imports:

```java
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.ruoyi.admission.domain.AdmStudent;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.web.domain.H5StudentLoginUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletRequest;
```

- [ ] **Step 3: Add auth controller**

Create `H5StudentAuthController.java`:

```java
@Anonymous
@RestController
@RequestMapping("/h5/student/auth")
public class H5StudentAuthController extends BaseController
{
    @Autowired
    private IAdmStudentService admStudentService;

    @Autowired
    private H5StudentTokenService h5StudentTokenService;

    @PostMapping("/register")
    public AjaxResult register(@RequestBody StudentRegisterBo bo)
    {
        AdmStudent student = admStudentService.registerStudent(bo);
        return success(toLoginVo(student));
    }

    @PostMapping("/login")
    public AjaxResult login(@RequestBody StudentLoginBo bo)
    {
        AdmStudent student = admStudentService.loginStudent(bo);
        return success(toLoginVo(student));
    }

    @PostMapping("/logout")
    public AjaxResult logout(HttpServletRequest request)
    {
        h5StudentTokenService.logout(request);
        return success();
    }

    @PostMapping("/send-reset-code")
    public AjaxResult sendResetCode(@RequestBody StudentResetPasswordBo bo)
    {
        return success("开发环境验证码为 123456");
    }

    @PostMapping("/reset-password")
    public AjaxResult resetPassword(@RequestBody StudentResetPasswordBo bo)
    {
        if (!"123456".equals(bo.getCode()))
        {
            return error("验证码不正确");
        }
        return toAjax(admStudentService.resetStudentPassword(bo));
    }

    private H5StudentLoginVo toLoginVo(AdmStudent student)
    {
        H5StudentLoginVo vo = new H5StudentLoginVo();
        vo.setToken(h5StudentTokenService.createToken(student));
        vo.setStudent(toProfileVo(student, null));
        return vo;
    }
}
```

Implement `toProfileVo` with phone masking and no password exposure.

- [ ] **Step 4: Add referrer promo parse endpoint**

In `H5ReferrerController`, add:

```java
@GetMapping("/promo/{promoCode}")
public AjaxResult promo(@PathVariable String promoCode)
{
    AdmReferrer referrer = admReferrerService.selectAdmReferrerByPromoCode(promoCode);
    if (referrer == null || "1".equals(referrer.getStatus()))
    {
        throw new ServiceException("推广链接不可用");
    }
    H5ReferrerBriefVo vo = new H5ReferrerBriefVo();
    vo.setReferrerId(referrer.getReferrerId());
    vo.setReferrerName(referrer.getReferrerName());
    vo.setPromoCode(referrer.getPromoCode());
    return success(vo);
}
```

- [ ] **Step 5: Compile**

Run:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admin -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 6: Commit**

```powershell
git add ruoyi-admin/src/main/java/com/ruoyi/web/domain/H5StudentLoginUser.java ruoyi-admin/src/main/java/com/ruoyi/web/service/H5StudentTokenService.java ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5StudentAuthController.java ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5ReferrerController.java
git commit -m "feat: add h5 student auth endpoints"
```

### Task 4: Authenticated Student Profile, Favorites, And Lead APIs

**Files:**

- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmStudentFavoriteService.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmStudentFavoriteServiceImpl.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmLeadService.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmLeadServiceImpl.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmLeadMapper.java`
- Modify: `ruoyi-admission/src/main/resources/mapper/admission/AdmLeadMapper.xml`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5StudentController.java`
- Modify: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5AdmissionController.java`
- Test: `ruoyi-admission/src/test/java/com/ruoyi/admission/service/impl/AdmStudentFavoriteServiceImplTest.java`

- [ ] **Step 1: Add favorite service test**

Create `AdmStudentFavoriteServiceImplTest.java`:

```java
@ExtendWith(MockitoExtension.class)
class AdmStudentFavoriteServiceImplTest
{
    @Mock
    private AdmStudentFavoriteMapper favoriteMapper;

    @Mock
    private AdmSchoolMapper schoolMapper;

    @InjectMocks
    private AdmStudentFavoriteServiceImpl service;

    @Test
    void favoriteSchoolIgnoresDuplicateFavorite()
    {
        AdmStudentFavorite existing = new AdmStudentFavorite();
        existing.setFavoriteId(10L);
        when(favoriteMapper.selectByStudentIdAndSchoolId(100L, 9001L)).thenReturn(existing);

        int rows = service.favoriteSchool(100L, 9001L);

        assertEquals(1, rows);
        verify(favoriteMapper, never()).insertAdmStudentFavorite(any());
    }

    @Test
    void favoriteSchoolRejectsDisabledSchool()
    {
        AdmSchool school = new AdmSchool();
        school.setSchoolId(9001L);
        school.setStatus("1");
        when(schoolMapper.selectAdmSchoolBySchoolId(9001L)).thenReturn(school);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.favoriteSchool(100L, 9001L));
        assertEquals("学校不存在或已停用", ex.getMessage());
    }
}
```

Run and expect failure:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admission -Dtest=AdmStudentFavoriteServiceImplTest test
```

- [ ] **Step 2: Implement favorite service**

`IAdmStudentFavoriteService`:

```java
List<AdmSchool> selectFavoriteSchoolsByStudentId(Long studentId);
int favoriteSchool(Long studentId, Long schoolId);
int cancelFavorite(Long studentId, Long schoolId);
int countByStudentId(Long studentId);
boolean isFavorite(Long studentId, Long schoolId);
```

`AdmStudentFavoriteServiceImpl`:

```java
@Override
public int favoriteSchool(Long studentId, Long schoolId)
{
    AdmSchool school = admSchoolMapper.selectAdmSchoolBySchoolId(schoolId);
    if (school == null || !"0".equals(school.getStatus()))
    {
        throw new ServiceException("学校不存在或已停用");
    }
    AdmStudentFavorite existing = favoriteMapper.selectByStudentIdAndSchoolId(studentId, schoolId);
    if (existing != null)
    {
        return 1;
    }
    AdmStudentFavorite favorite = new AdmStudentFavorite();
    favorite.setStudentId(studentId);
    favorite.setSchoolId(schoolId);
    return favoriteMapper.insertAdmStudentFavorite(favorite);
}
```

Implement the remaining methods:

```java
@Override
public List<AdmSchool> selectFavoriteSchoolsByStudentId(Long studentId)
{
    return favoriteMapper.selectFavoriteSchoolsByStudentId(studentId);
}

@Override
public int cancelFavorite(Long studentId, Long schoolId)
{
    return favoriteMapper.deleteByStudentIdAndSchoolId(studentId, schoolId);
}

@Override
public int countByStudentId(Long studentId)
{
    return favoriteMapper.countByStudentId(studentId);
}

@Override
public boolean isFavorite(Long studentId, Long schoolId)
{
    return favoriteMapper.selectByStudentIdAndSchoolId(studentId, schoolId) != null;
}
```

- [ ] **Step 3: Add lead-by-student service**

Add to `AdmLeadMapper`:

```java
AdmLead selectValidAdmLeadByStudentId(Long studentId);
```

If the method already exists, verify XML returns `lead_id`, `student_id`, `referrer_id`, `school_id`, `lead_status`, and `apply_time`.

Add to `IAdmLeadService`:

```java
AdmLead selectValidLeadByStudentId(Long studentId);

AdmLead applySchoolByStudentId(Long studentId, Long schoolId, String remark);
```

Implement:

```java
@Override
public AdmLead selectValidLeadByStudentId(Long studentId)
{
    return admLeadMapper.selectValidAdmLeadByStudentId(studentId);
}

@Override
@Transactional
public AdmLead applySchoolByStudentId(Long studentId, Long schoolId, String remark)
{
    ApplySchoolBo bo = new ApplySchoolBo();
    bo.setStudentId(studentId);
    bo.setSchoolId(schoolId);
    bo.setRemark(remark);
    return applySchool(bo);
}
```

- [ ] **Step 4: Add authenticated controller**

Create `H5StudentController.java` with class-level `@Anonymous`, because Spring Security should not attempt to interpret student tokens as admin tokens. Every protected endpoint must call `h5StudentTokenService.requireStudentId(request)` before accessing student data.

Required endpoints:

```java
@GetMapping("/home")
public AjaxResult home(HttpServletRequest request)

@GetMapping("/profile")
public AjaxResult profile(HttpServletRequest request)

@PutMapping("/profile")
public AjaxResult updateProfile(HttpServletRequest request, @RequestBody StudentProfileBo bo)

@PostMapping("/referrer/bind")
public AjaxResult bindReferrer(HttpServletRequest request, @RequestBody StudentBindReferrerBo bo)

@GetMapping("/favorites")
public AjaxResult favorites(HttpServletRequest request)

@PostMapping("/favorites/{schoolId}")
public AjaxResult favorite(HttpServletRequest request, @PathVariable Long schoolId)

@DeleteMapping("/favorites/{schoolId}")
public AjaxResult cancelFavorite(HttpServletRequest request, @PathVariable Long schoolId)

@GetMapping("/lead")
public AjaxResult lead(HttpServletRequest request)

@PostMapping("/lead/apply")
public AjaxResult apply(HttpServletRequest request, @RequestBody ApplySchoolBo bo)
```

Endpoint path prefix:

```java
@RequestMapping("/h5/student")
```

For `apply`, ignore `bo.getStudentId()` and call:

```java
Long studentId = h5StudentTokenService.requireStudentId(request);
return success(toLeadVo(admLeadService.applySchoolByStudentId(studentId, bo.getSchoolId(), bo.getRemark())));
```

- [ ] **Step 5: Add favorite state to school responses**

Keep anonymous school list/detail unchanged. For logged-in UI, H5 can mark favorite state from `/h5/student/favorites`; do not require anonymous endpoints to parse optional token in this task.

- [ ] **Step 6: Run tests and compile**

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admission -Dtest=AdmStudentFavoriteServiceImplTest test
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admin -am -DskipTests compile
```

Expected: tests PASS and compile `BUILD SUCCESS`.

- [ ] **Step 7: Commit**

```powershell
git add ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmStudentFavorite.java ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmStudentFavoriteMapper.java ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmLeadMapper.java ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmStudentFavoriteService.java ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmLeadService.java ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmStudentFavoriteServiceImpl.java ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmLeadServiceImpl.java ruoyi-admission/src/main/resources/mapper/admission/AdmStudentFavoriteMapper.xml ruoyi-admission/src/main/resources/mapper/admission/AdmLeadMapper.xml ruoyi-admission/src/test/java/com/ruoyi/admission/service/impl/AdmStudentFavoriteServiceImplTest.java ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5StudentController.java ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5AdmissionController.java
git commit -m "feat: add h5 student profile favorites lead api"
```

### Task 5: Admin Student Account Controls

**Files:**

- Modify: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/AdmStudentController.java`
- Modify: `ruoyi-ui/src/api/admission/student.js`
- Modify: `ruoyi-ui/src/views/admission/student/index.vue`

- [ ] **Step 1: Add admin endpoints**

In `AdmStudentController`, add:

```java
@PreAuthorize("@ss.hasPermi('admission:student:edit')")
@Log(title = "Admission student password reset", businessType = BusinessType.UPDATE)
@PutMapping("/{studentId}/password")
public AjaxResult resetPassword(@PathVariable Long studentId, @RequestBody AdmStudent admStudent)
{
    return toAjax(admStudentService.resetStudentPasswordByAdmin(studentId, admStudent.getPasswordHash(), getUsername()));
}

@PreAuthorize("@ss.hasPermi('admission:student:edit')")
@Log(title = "Admission student login status", businessType = BusinessType.UPDATE)
@PutMapping("/{studentId}/login-status/{loginStatus}")
public AjaxResult changeLoginStatus(@PathVariable Long studentId, @PathVariable String loginStatus)
{
    return toAjax(admStudentService.changeLoginStatus(studentId, loginStatus, getUsername()));
}
```

Use request field `passwordHash` as the plain temporary password only for this endpoint. The service hashes it before storage. Do not return the password value.

- [ ] **Step 2: Add admin API methods**

In `ruoyi-ui/src/api/admission/student.js`:

```js
export function resetStudentPassword(studentId, password) {
  return request({
    url: '/admission/student/' + studentId + '/password',
    method: 'put',
    data: { passwordHash: password }
  })
}

export function changeStudentLoginStatus(studentId, loginStatus) {
  return request({
    url: '/admission/student/' + studentId + '/login-status/' + loginStatus,
    method: 'put'
  })
}
```

- [ ] **Step 3: Update admin list columns**

In `ruoyi-ui/src/views/admission/student/index.vue`, add table columns:

```vue
<el-table-column label="登录状态" align="center" prop="loginStatus" width="90">
  <template slot-scope="scope">
    <el-tag :type="scope.row.loginStatus === '1' ? 'danger' : 'success'">
      {{ scope.row.loginStatus === '1' ? '禁用' : '正常' }}
    </el-tag>
  </template>
</el-table-column>
<el-table-column label="最后登录" align="center" prop="lastLoginTime" width="160" />
```

Add operation buttons:

```vue
<el-button size="mini" type="text" icon="el-icon-lock" @click="handleResetPassword(scope.row)" v-hasPermi="['admission:student:edit']">重置密码</el-button>
<el-button size="mini" type="text" icon="el-icon-switch-button" @click="handleLoginStatus(scope.row)" v-hasPermi="['admission:student:edit']">
  {{ scope.row.loginStatus === '1' ? '启用登录' : '禁用登录' }}
</el-button>
```

Increase operation column width to `330`.

- [ ] **Step 4: Add admin dialog logic**

Import new API functions:

```js
import { listStudent, getStudent, updateStudent, changeStudentReferrer, resetStudentPassword, changeStudentLoginStatus } from '@/api/admission/student'
```

Add data:

```js
passwordOpen: false,
passwordForm: {
  studentId: undefined,
  password: undefined
},
passwordRules: {
  password: [{ required: true, message: '新密码不能为空', trigger: 'blur' }]
}
```

Add dialog:

```vue
<el-dialog title="重置学生密码" :visible.sync="passwordOpen" width="420px" append-to-body>
  <el-form ref="passwordForm" :model="passwordForm" :rules="passwordRules" label-width="90px">
    <el-form-item label="学生ID">
      <el-input v-model="passwordForm.studentId" disabled />
    </el-form-item>
    <el-form-item label="新密码" prop="password">
      <el-input v-model="passwordForm.password" show-password placeholder="请输入新密码" />
    </el-form-item>
  </el-form>
  <div slot="footer" class="dialog-footer">
    <el-button type="primary" @click="submitPassword">确 定</el-button>
    <el-button @click="passwordOpen = false">取 消</el-button>
  </div>
</el-dialog>
```

Add methods:

```js
handleResetPassword(row) {
  this.passwordForm = { studentId: row.studentId, password: undefined }
  this.passwordOpen = true
},
submitPassword() {
  this.$refs['passwordForm'].validate(valid => {
    if (valid) {
      resetStudentPassword(this.passwordForm.studentId, this.passwordForm.password).then(() => {
        this.$modal.msgSuccess('重置成功')
        this.passwordOpen = false
      })
    }
  })
},
handleLoginStatus(row) {
  const nextStatus = row.loginStatus === '1' ? '0' : '1'
  const text = nextStatus === '1' ? '禁用' : '启用'
  this.$modal.confirm('确认' + text + '该学生登录吗？').then(() => {
    return changeStudentLoginStatus(row.studentId, nextStatus)
  }).then(() => {
    this.$modal.msgSuccess(text + '成功')
    this.getList()
  })
}
```

- [ ] **Step 5: Build admin UI**

Run:

```powershell
npm run build:prod
```

Working directory:

```text
D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-ui
```

Expected: build completes. Existing asset-size warnings are acceptable.

- [ ] **Step 6: Compile backend**

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admin -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 7: Commit**

```powershell
git add ruoyi-admin/src/main/java/com/ruoyi/web/controller/admission/AdmStudentController.java ruoyi-ui/src/api/admission/student.js ruoyi-ui/src/views/admission/student/index.vue
git commit -m "feat: add admin student account controls"
```

### Task 6: H5 Auth Foundation, Router Guards, And Shared Mobile Components

**Files:**

- Create: `ruoyi-h5/src/utils/auth.js`
- Modify: `ruoyi-h5/src/utils/request.js`
- Create: `ruoyi-h5/src/api/studentAuth.js`
- Create: `ruoyi-h5/src/api/student.js`
- Modify: `ruoyi-h5/src/router/index.js`
- Create: shared components listed in file structure.
- Modify: `ruoyi-h5/src/assets/styles/admission-h5.scss`
- Modify: `ruoyi-h5/src/App.vue`

- [ ] **Step 1: Add auth storage helper**

Create `auth.js`:

```js
const STUDENT_TOKEN_KEY = 'h5_student_token'
const STUDENT_INFO_KEY = 'h5_student_info'
const REFERRER_LOGIN_KEY = 'h5_referrer_login'

export function getStudentToken() {
  return localStorage.getItem(STUDENT_TOKEN_KEY)
}

export function setStudentToken(token) {
  localStorage.setItem(STUDENT_TOKEN_KEY, token)
}

export function removeStudentToken() {
  localStorage.removeItem(STUDENT_TOKEN_KEY)
}

export function getStudentInfo() {
  const value = localStorage.getItem(STUDENT_INFO_KEY)
  return value ? JSON.parse(value) : null
}

export function setStudentInfo(student) {
  localStorage.setItem(STUDENT_INFO_KEY, JSON.stringify(student || {}))
}

export function clearStudentAuth() {
  removeStudentToken()
  localStorage.removeItem(STUDENT_INFO_KEY)
}

export function getReferrerLogin() {
  const value = localStorage.getItem(REFERRER_LOGIN_KEY)
  return value ? JSON.parse(value) : null
}

export function setReferrerLogin(value) {
  localStorage.setItem(REFERRER_LOGIN_KEY, JSON.stringify(value || {}))
}
```

- [ ] **Step 2: Inject student token in request**

Modify request interceptor:

```js
import { getStudentToken, clearStudentAuth } from '@/utils/auth'

service.interceptors.request.use(config => {
  const token = getStudentToken()
  if (token && !config.headers.Authorization) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
}, error => Promise.reject(error))
```

In response interceptor, handle auth expiration:

```js
if (code === 401) {
  clearStudentAuth()
}
```

Do not remove existing Element UI error message behavior.

- [ ] **Step 3: Add API modules**

`studentAuth.js`:

```js
import request from '@/utils/request'

export function registerStudent(data) {
  return request({ url: '/h5/student/auth/register', method: 'post', data, headers: { isToken: false } })
}

export function loginStudent(data) {
  return request({ url: '/h5/student/auth/login', method: 'post', data, headers: { isToken: false } })
}

export function logoutStudent() {
  return request({ url: '/h5/student/auth/logout', method: 'post' })
}

export function sendResetCode(data) {
  return request({ url: '/h5/student/auth/send-reset-code', method: 'post', data, headers: { isToken: false } })
}

export function resetPassword(data) {
  return request({ url: '/h5/student/auth/reset-password', method: 'post', data, headers: { isToken: false } })
}
```

`student.js`:

```js
import request from '@/utils/request'

export function getStudentHome() {
  return request({ url: '/h5/student/home', method: 'get' })
}

export function getStudentProfile() {
  return request({ url: '/h5/student/profile', method: 'get' })
}

export function updateStudentProfile(data) {
  return request({ url: '/h5/student/profile', method: 'put', data })
}

export function bindStudentReferrer(data) {
  return request({ url: '/h5/student/referrer/bind', method: 'post', data })
}

export function listStudentFavorites() {
  return request({ url: '/h5/student/favorites', method: 'get' })
}

export function favoriteSchool(schoolId) {
  return request({ url: '/h5/student/favorites/' + schoolId, method: 'post' })
}

export function cancelFavoriteSchool(schoolId) {
  return request({ url: '/h5/student/favorites/' + schoolId, method: 'delete' })
}

export function getStudentLead() {
  return request({ url: '/h5/student/lead', method: 'get' })
}

export function applyStudentSchool(data) {
  return request({ url: '/h5/student/lead/apply', method: 'post', data })
}

export function getPromoReferrer(promoCode) {
  return request({ url: '/h5/referrer/promo/' + promoCode, method: 'get', headers: { isToken: false } })
}
```

- [ ] **Step 4: Update router**

Add routes:

```js
{
  path: '/',
  redirect: '/student/home'
},
{
  path: '/student/login',
  component: () => import('@/views/student/login')
},
{
  path: '/student/forgot-password',
  component: () => import('@/views/student/forgotPassword')
},
{
  path: '/student/home',
  component: () => import('@/views/student/home')
},
{
  path: '/student/profile',
  component: () => import('@/views/student/profile'),
  meta: { requiresStudentAuth: true }
},
{
  path: '/student/favorites',
  component: () => import('@/views/student/favorites'),
  meta: { requiresStudentAuth: true }
},
{
  path: '/student/lead',
  component: () => import('@/views/student/lead'),
  meta: { requiresStudentAuth: true }
},
{
  path: '/student/bind-referrer',
  component: () => import('@/views/student/bindReferrer'),
  meta: { requiresStudentAuth: true }
}
```

Keep existing school and referrer routes.

Add guard:

```js
router.beforeEach((to, from, next) => {
  if (to.meta && to.meta.requiresStudentAuth && !getStudentToken()) {
    next({
      path: '/student/login',
      query: {
        redirect: to.fullPath,
        code: to.query.code
      }
    })
    return
  }
  next()
})
```

Export the router instance as a named variable before adding `beforeEach`.

- [ ] **Step 5: Add shared components**

Create:

`StudentBottomNav.vue` with fixed four-tab nav: 首页、学校、收藏、我的. Use `this.$router.push(path)` and active state based on `$route.path`.

`SchoolCard.vue` props:

```js
props: {
  school: { type: Object, required: true },
  favorite: { type: Boolean, default: false },
  showFavorite: { type: Boolean, default: true }
}
```

Emit:

```js
this.$emit('favorite', this.school)
this.$emit('open', this.school)
```

`FavoriteButton.vue` props:

```js
props: {
  active: { type: Boolean, default: false },
  loading: { type: Boolean, default: false }
}
```

`EmptyState.vue` props:

```js
props: {
  title: { type: String, required: true },
  description: { type: String, default: '' },
  actionText: { type: String, default: '' }
}
```

No emoji icons. Use Element UI icons such as `el-icon-star-on`, `el-icon-school`, `el-icon-user`, `el-icon-document`.

- [ ] **Step 6: Update styles**

Add design tokens to `admission-h5.scss`:

```scss
:root {
  --student-primary: #0369A1;
  --student-secondary: #0EA5E9;
  --student-action: #22C55E;
  --student-cta: #F97316;
  --student-bg: #F0F9FF;
  --student-surface: #FFFFFF;
  --student-text: #0F172A;
  --student-muted: #475569;
  --student-border: #E2E8F0;
}
```

Add classes:

```scss
.student-shell {
  min-height: 100vh;
  background: var(--student-bg);
  color: var(--student-text);
  padding-bottom: 72px;
}

.student-page {
  padding: 16px;
}

.student-card {
  background: var(--student-surface);
  border: 1px solid var(--student-border);
  border-radius: 8px;
}

.student-primary-button {
  min-height: 44px;
  border-radius: 8px;
}
```

Avoid decorative orbs and card-inside-card patterns.

- [ ] **Step 7: Build H5**

Run:

```powershell
npm run build:prod
```

Working directory:

```text
D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-h5
```

Expected: build completes. Existing chunk size warnings are acceptable.

- [ ] **Step 8: Commit**

```powershell
git add ruoyi-h5/src/utils/auth.js ruoyi-h5/src/utils/request.js ruoyi-h5/src/api/studentAuth.js ruoyi-h5/src/api/student.js ruoyi-h5/src/router/index.js ruoyi-h5/src/components ruoyi-h5/src/assets/styles/admission-h5.scss ruoyi-h5/src/App.vue
git commit -m "feat: add h5 student auth foundation"
```

### Task 7: H5 Registration, Login, Forgot Password, And Referrer Binding Pages

**Files:**

- Modify: `ruoyi-h5/src/views/student/register.vue`
- Create: `ruoyi-h5/src/views/student/login.vue`
- Create: `ruoyi-h5/src/views/student/forgotPassword.vue`
- Create: `ruoyi-h5/src/views/student/bindReferrer.vue`

- [ ] **Step 1: Update register page behavior**

Register page must:

- Read `code` from `$route.query.code`.
- Include password and confirm password fields.
- Allow empty promo code.
- Use `registerStudent` from `@/api/studentAuth`.
- Save token and student info via `setStudentToken` and `setStudentInfo`.
- Redirect to `$route.query.redirect || '/student/home'`.

Validation object:

```js
rules: {
  studentName: [{ required: true, message: '请输入学生姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请再次输入密码', trigger: 'blur' }],
  examScore: [{ required: true, message: '请输入中考分数', trigger: 'blur' }],
  district: [{ required: true, message: '请输入所在区县', trigger: 'blur' }]
}
```

Submit guard:

```js
if (this.form.password !== this.form.confirmPassword) {
  this.$message.error('两次输入的密码不一致')
  return
}
```

- [ ] **Step 2: Add login page**

`login.vue` must include:

- Phone field with `type="tel"` and `inputmode="numeric"`.
- Password field with `show-password`.
- Login button with loading state.
- Register link carrying `code` and `redirect`.
- Forgot password link.

After login:

```js
loginStudent(this.form).then(response => {
  setStudentToken(response.data.token)
  setStudentInfo(response.data.student)
  if (this.$route.query.code && !response.data.student.referrerId) {
    this.$router.replace({ path: '/student/bind-referrer', query: { code: this.$route.query.code, redirect: this.$route.query.redirect } })
    return
  }
  this.$router.replace(this.$route.query.redirect || '/student/home')
})
```

- [ ] **Step 3: Add forgot password page**

`forgotPassword.vue` fields:

- phone
- code
- password
- confirmPassword

Actions:

```js
sendResetCode({ phone: this.form.phone }).then(() => {
  this.$message.success('验证码已发送，开发环境验证码为 123456')
})
```

```js
resetPassword({
  phone: this.form.phone,
  code: this.form.code,
  password: this.form.password
}).then(() => {
  this.$message.success('密码已重置，请重新登录')
  this.$router.replace('/student/login')
})
```

- [ ] **Step 4: Add bind referrer page**

`bindReferrer.vue` must:

- Read `code` query.
- Call `getPromoReferrer(code)` to show referrer name and promo code.
- Call `bindStudentReferrer({ promoCode: code })` on confirm.
- If no code, show manual promo code input.
- If backend says already bound, show message and route to `/student/home`.

State copy:

```text
确认绑定该推荐人后，后续报名成功产生的佣金归属将按该推荐人记录。学生端绑定后不可自行修改。
```

- [ ] **Step 5: Build H5**

Run:

```powershell
npm run build:prod
```

Working directory:

```text
D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-h5
```

Expected: build completes.

- [ ] **Step 6: Commit**

```powershell
git add ruoyi-h5/src/views/student/register.vue ruoyi-h5/src/views/student/login.vue ruoyi-h5/src/views/student/forgotPassword.vue ruoyi-h5/src/views/student/bindReferrer.vue
git commit -m "feat: add h5 student auth pages"
```

### Task 8: H5 Student Home, Profile, Favorites, Lead, And School Actions

**Files:**

- Create: `ruoyi-h5/src/views/student/home.vue`
- Create: `ruoyi-h5/src/views/student/profile.vue`
- Create: `ruoyi-h5/src/views/student/favorites.vue`
- Create: `ruoyi-h5/src/views/student/lead.vue`
- Modify: `ruoyi-h5/src/views/student/schools.vue`
- Modify: `ruoyi-h5/src/views/student/schoolDetail.vue`
- Modify: `ruoyi-h5/src/views/student/success.vue`

- [ ] **Step 1: Add home page**

`home.vue` loads `getStudentHome()` if token exists; otherwise shows anonymous home with login/register CTAs and school entry.

Logged-in modules:

```js
data() {
  return {
    loading: false,
    home: {
      student: {},
      lead: null,
      favoriteCount: 0,
      recommendSchools: []
    }
  }
}
```

Quick actions:

- `/student/profile`
- `/student/lead`
- `/student/favorites`
- `/student/schools`

Recommended school cards use `SchoolCard`.

- [ ] **Step 2: Add profile page**

`profile.vue` uses `getStudentProfile()` and `updateStudentProfile()`.

Editable fields:

```js
studentName
examScore
district
graduateSchool
parentPhone
```

Disabled display fields:

```js
phoneMasked
referrerName
```

On save:

```js
updateStudentProfile(this.form).then(response => {
  setStudentInfo(response.data)
  this.$message.success('保存成功')
})
```

- [ ] **Step 3: Add favorites page**

`favorites.vue` loads `listStudentFavorites()`. For each school:

- Show `SchoolCard`.
- Clicking cancel calls `cancelFavoriteSchool(school.schoolId)`.
- Empty state title: `还没有收藏学校`.
- Empty action goes to `/student/schools`.

- [ ] **Step 4: Add lead page**

`lead.vue` loads `getStudentLead()`.

No lead:

```text
你还没有提交报名，可以先浏览学校并选择心仪学校报名。
```

With lead:

- School name.
- Apply time.
- Lead status tag.
- Follow-up description.

- [ ] **Step 5: Update school list**

`schools.vue` must:

- Stay accessible without login.
- Use `SchoolCard`.
- Search by school name locally if backend has no search parameter yet.
- On favorite action:

```js
if (!getStudentToken()) {
  this.$router.push({ path: '/student/login', query: { redirect: this.$route.fullPath } })
  return
}
favoriteSchool(school.schoolId).then(() => {
  this.$message.success('已收藏')
  this.loadFavorites()
})
```

- Load favorite IDs only when logged in:

```js
listStudentFavorites().then(response => {
  this.favoriteIds = response.data.map(item => item.schoolId)
})
```

- [ ] **Step 6: Update school detail**

`schoolDetail.vue` must:

- Keep anonymous loading.
- Use fixed bottom action bar with 收藏 and 立即报名.
- On favorite: require login and call favorite/cancel API.
- On apply: require login, show confirm modal, call `applyStudentSchool({ schoolId: this.school.schoolId })`.
- On success route to `/student/success`.

Confirm copy:

```text
确认报名该学校吗？提交后将生成报名线索，已有有效报名时不能重复报名其他学校。
```

- [ ] **Step 7: Update success page**

`success.vue` should link to:

- `/student/lead`
- `/student/schools`
- `/student/home`

Do not require `studentId` query.

- [ ] **Step 8: Build H5**

Run:

```powershell
npm run build:prod
```

Working directory:

```text
D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-h5
```

Expected: build completes.

- [ ] **Step 9: Commit**

```powershell
git add ruoyi-h5/src/views/student/home.vue ruoyi-h5/src/views/student/profile.vue ruoyi-h5/src/views/student/favorites.vue ruoyi-h5/src/views/student/lead.vue ruoyi-h5/src/views/student/schools.vue ruoyi-h5/src/views/student/schoolDetail.vue ruoyi-h5/src/views/student/success.vue
git commit -m "feat: add h5 student app pages"
```

### Task 9: Compatibility Cleanup And Documentation

**Files:**

- Modify: `docs/admission-h5-startup.md`
- Modify: `docs/admission-acceptance-checklist.md`
- Optional modify: `ruoyi-h5/src/api/admission.js`

- [ ] **Step 1: Remove old student registration API usage**

Search:

```powershell
rg -n "registerStudent\\(|/h5/admission/student/register|applySchool\\(|/h5/admission/apply" ruoyi-h5/src
```

Expected after cleanup:

- Existing anonymous admission APIs for school list/detail/recommend may remain in `admission.js`.
- Student registration should use `/h5/student/auth/register`.
- Student application should use `/h5/student/lead/apply`.

- [ ] **Step 2: Update startup docs**

In `docs/admission-h5-startup.md`, update local access examples:

```text
http://localhost:8081/#/student/home
http://localhost:8081/#/student/register?code=GZTEST001
http://localhost:8081/#/student/login
http://localhost:8081/#/student/schools
http://localhost:8081/#/referrer/login
```

Add test student flow:

```text
学生端测试流程：注册 -> 登录 -> 编辑资料 -> 收藏学校 -> 报名学校 -> 查看我的报名。
开发环境忘记密码验证码：123456。
```

- [ ] **Step 3: Update acceptance checklist**

Add checklist rows:

```markdown
- [ ] 学生可使用手机号和密码注册、登录、退出。
- [ ] 学生忘记密码可通过验证码重置，开发环境验证码为 `123456`。
- [ ] 学生可无推荐人注册。
- [ ] 推广链接可在注册时绑定推荐人。
- [ ] 已登录未绑定学生打开推广链接时可确认绑定推荐人。
- [ ] 已绑定学生不能在学生端改绑推荐人。
- [ ] 学生可编辑基础资料，手机号和推荐人不可编辑。
- [ ] 未登录可浏览学校列表和详情。
- [ ] 未登录点击收藏、报名、收藏页、我的页会跳转登录并回跳。
- [ ] 学生可收藏和取消收藏学校。
- [ ] 收藏学校不会生成报名线索。
- [ ] 报名仍然只选择学校，且一个学生只能有一个有效报名线索。
```

- [ ] **Step 4: Run documentation search**

```powershell
rg -n "student/login|student/home|student/favorites|123456|真实可扫码二维码|ruoyi-h5" docs/admission-h5-startup.md docs/admission-acceptance-checklist.md
```

Expected: all relevant terms are present.

- [ ] **Step 5: Commit**

```powershell
git add docs/admission-h5-startup.md docs/admission-acceptance-checklist.md ruoyi-h5/src/api/admission.js
git commit -m "docs: update student h5 account acceptance"
```

If `ruoyi-h5/src/api/admission.js` had no changes, omit it from `git add`.

### Task 10: End-To-End Verification

**Files:**

- No planned source edits.

- [ ] **Step 1: Check Git status**

Run:

```powershell
git status --short
```

Expected allowed uncommitted items only:

```text
 M ruoyi-admin/src/main/resources/application-druid.yml
untracked ruoyi-h5/package-lock.json
untracked sql/admission_test_data_20260524.sql
```

If other source files are shown, inspect and either commit intended changes or fix accidental edits.

- [ ] **Step 2: Backend tests and compile**

Run:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admission test
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admin -am -DskipTests compile
```

Expected: tests PASS and compile `BUILD SUCCESS`.

- [ ] **Step 3: Admin UI build**

Run:

```powershell
npm run build:prod
```

Working directory:

```text
D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-ui
```

Expected: build completes. Existing asset-size warnings are acceptable.

- [ ] **Step 4: H5 build**

Run:

```powershell
npm run build:prod
```

Working directory:

```text
D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-h5
```

Expected: build completes. Existing chunk-size warnings are acceptable.

- [ ] **Step 5: Static route and API checks**

Run:

```powershell
rg -n "/h5/student/auth/register|/h5/student/auth/login|/h5/student/favorites|/h5/student/lead/apply|requiresStudentAuth|h5_student_token" ruoyi-h5/src ruoyi-admin/src/main/java
rg -n "password_hash|login_status|adm_student_favorite" sql/admission_20260524.sql ruoyi-admission/src/main/resources/mapper/admission
rg -n "views/h5|api/h5|admission-h5|/h5/student|/h5/referrer|/h5/\\*\\*" ruoyi-ui/src
```

Expected:

- First search finds H5 student auth and protected API references.
- Second search finds schema and mapper support.
- Third search has no matches in `ruoyi-ui/src`; admin remains decoupled from H5 pages.

- [ ] **Step 6: Manual browser smoke test**

Start backend and H5 dev server:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admin -am -DskipTests compile
```

Then run backend from IDE or known local startup method, and:

```powershell
npm run dev
```

Working directory:

```text
D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-h5
```

Open:

```text
http://localhost:8081/#/student/home
http://localhost:8081/#/student/register?code=GZTEST001
http://localhost:8081/#/student/login
http://localhost:8081/#/student/schools
```

Manual checks:

- Register a new student with no promo code.
- Log out and log in with the same phone/password.
- Edit profile fields.
- Open a promo link while logged in and bind referrer if unbound.
- Browse school list/detail without login.
- Click favorite while logged out and confirm login redirect.
- Favorite and unfavorite a school while logged in.
- Apply to one school and verify duplicate application is blocked.
- Check admin student list shows login status and reset/disable controls.

- [ ] **Step 7: Commit verification-only fixes if needed**

If verification reveals small fixes, commit them with targeted messages, for example:

```powershell
git add ruoyi-h5/src/views/student/schoolDetail.vue
git commit -m "fix: polish h5 student account flow"
```

Do not commit build output, `node_modules`, local DB config, or test-data scratch files.

## Execution Notes

- Use `apply_patch` for manual edits.
- Do not revert user-local changes in `ruoyi-admin/src/main/resources/application-druid.yml`.
- Do not stage `ruoyi-h5/package-lock.json` unless the user explicitly decides to track it.
- Do not stage `sql/admission_test_data_20260524.sql` unless the user explicitly asks to include test data.
- Keep `ruoyi-ui` admin UI in RuoYi style; do not import H5 APP styles into `ruoyi-ui`.
- Keep `ruoyi-h5` production `publicPath` as `/h5/` and router mode as `hash`.
- Prefer small commits at the end of each task.

## Acceptance Summary

The implementation is complete when:

- Student can register with phone and password, with or without promo code.
- Student can log in, log out, and reset password with development verification code.
- Student token is required for profile, favorites, referrer binding, and lead endpoints.
- Student cannot edit phone or change bound referrer from H5.
- Admin can still change student referrer and can manage student login status/password.
- School list/detail remain browsable without login.
- Favorites are personal and do not create leads.
- Applying to a school uses current student identity from token, not a trusted frontend `studentId`.
- H5 UI follows the confirmed education mobile APP design system.
- `ruoyi-ui`, `ruoyi-h5`, and backend compile/build verification pass.
