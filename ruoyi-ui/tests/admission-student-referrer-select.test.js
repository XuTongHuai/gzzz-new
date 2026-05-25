const assert = require('assert')
const fs = require('fs')
const path = require('path')

const studentViewPath = path.join(__dirname, '..', 'src', 'views', 'admission', 'student', 'index.vue')
const studentApiPath = path.join(__dirname, '..', 'src', 'api', 'admission', 'student.js')
const source = fs.readFileSync(studentViewPath, 'utf8')
const apiSource = fs.readFileSync(studentApiPath, 'utf8')

assert(
  source.includes('label="学生姓名"') && source.includes('referrerForm.studentName'),
  'referrer dialog should show studentName instead of studentId'
)

assert(
  !source.includes('<el-input v-model="referrerForm.studentId" disabled'),
  'referrer dialog should not display studentId as the primary student field'
)

assert(
  !source.includes('<el-input-number v-model="referrerForm.referrerId"'),
  'referrer dialog should not use a numeric input for referrerId'
)

assert(
  source.includes('<el-select') && source.includes('v-model="referrerForm.referrerId"'),
  'referrer dialog should use an el-select bound to referrerForm.referrerId'
)

assert(
  source.includes('clearable'),
  'referrer select should be clearable so students can have no referrer'
)

assert(
  source.includes('label="不关联介绍人"'),
  'referrer select should include an explicit empty option'
)

assert(
  source.includes(':value="unboundReferrerValue"'),
  'empty referrer option should use the unbound referrer sentinel value'
)

assert(
  source.includes('normalizeReferrerId'),
  'student view should normalize the empty referrer option to null before submit'
)

assert(
  source.includes("import { listReferrer } from '@/api/admission/referrer'"),
  'student view should import listReferrer to load referrer options'
)

assert(
  source.includes('referrerOptions') && source.includes('getReferrerOptions'),
  'student view should keep and load referrer options'
)

assert(
  source.includes('formatReferrerOption'),
  'student view should format referrer options with readable labels'
)

assert(
  apiSource.includes("url: '/admission/student/' + studentId + '/referrer'"),
  'changeStudentReferrer should call the body-based endpoint that supports null referrerId'
)

assert(
  apiSource.includes('data: { referrerId: referrerId }'),
  'changeStudentReferrer should send referrerId in the request body'
)
