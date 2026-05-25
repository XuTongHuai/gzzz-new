# Referrer H5 Account Login UI Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add account/password login to the referrer H5 side and restyle referrer pages to match the confirmed student H5 UI direction.

**Architecture:** Backend keeps referrer H5 as lightweight public endpoints but moves credential checks into `IAdmReferrerService`. Frontend keeps the standalone `ruoyi-h5` app and adds a small referrer navigation component while reusing the student H5 design tokens and page rhythm.

**Tech Stack:** Java Spring Boot, MyBatis, RuoYi common security utilities, Vue 2, Element UI, SCSS, Node-based static tests.

---

### Task 1: Lock Login Behavior With Tests

**Files:**
- Modify: `ruoyi-admission/src/test/java/com/ruoyi/admission/service/impl/AdmReferrerServiceImplTest.java`
- Create: `ruoyi-h5/test/referrer-h5-ui.test.js`

- [ ] Add service tests for phone account login, promo-code account login, wrong password rejection, and generated initial password hash.
- [ ] Add H5 static test that checks referrer login uses `account` and `password`, not `promoCode`.
- [ ] Run the focused tests and confirm they fail before implementation.

### Task 2: Backend Account Password Login

**Files:**
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/AdmReferrer.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/domain/bo/ReferrerLoginBo.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/mapper/AdmReferrerMapper.java`
- Modify: `ruoyi-admission/src/main/resources/mapper/admission/AdmReferrerMapper.xml`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/IAdmReferrerService.java`
- Modify: `ruoyi-admission/src/main/java/com/ruoyi/admission/service/impl/AdmReferrerServiceImpl.java`
- Modify: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5ReferrerController.java`
- Modify: `sql/admission_20260524.sql`
- Create: `sql/admission_referrer_password_upgrade_20260525.sql`

- [ ] Add `passwordHash` mapping and SQL column.
- [ ] Add `loginReferrer(account, password)` in the referrer service.
- [ ] Update the H5 referrer controller to call the service.
- [ ] Keep legacy blank-password data usable with phone-last-six initial password.

### Task 3: Referrer H5 UI

**Files:**
- Create: `ruoyi-h5/src/components/ReferrerBottomNav.vue`
- Modify: `ruoyi-h5/src/components/StudentAppHeader.vue`
- Modify: `ruoyi-h5/src/views/referrer/login.vue`
- Modify: `ruoyi-h5/src/views/referrer/dashboard.vue`
- Modify: `ruoyi-h5/src/views/referrer/promo.vue`
- Modify: `ruoyi-h5/src/views/referrer/students.vue`
- Modify: `ruoyi-h5/src/assets/styles/admission-h5.scss`

- [ ] Replace login fields with account/password.
- [ ] Add referrer bottom navigation.
- [ ] Restyle dashboard, promo, and student pages with the confirmed mobile UI direction.
- [ ] Preserve session storage keys used by existing stats and students pages.

### Task 4: Verification

**Files:**
- Verify only.

- [ ] Run `mvn -pl ruoyi-admission "-Dtest=AdmReferrerServiceImplTest" test`.
- [ ] Run `node test/referrer-h5-ui.test.js`.
- [ ] Run existing H5 tests.
- [ ] Run `npm run build:prod` in `ruoyi-h5`.
