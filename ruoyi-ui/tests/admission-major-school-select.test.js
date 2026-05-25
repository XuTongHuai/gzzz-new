const assert = require('assert')
const fs = require('fs')
const path = require('path')

const majorViewPath = path.join(__dirname, '..', 'src', 'views', 'admission', 'major', 'index.vue')
const source = fs.readFileSync(majorViewPath, 'utf8')

assert(
  !source.includes('<el-input-number v-model="form.schoolId"'),
  'major form should not use a numeric input for schoolId'
)

assert(
  source.includes('<el-select') && source.includes('v-model="form.schoolId"'),
  'major form should use an el-select bound to form.schoolId'
)

assert(
  source.includes("import { listSchool } from '@/api/admission/school'"),
  'major view should import listSchool to load school options'
)

assert(
  source.includes('schoolOptions') && source.includes('getSchoolOptions'),
  'major view should keep and load school options'
)

assert(
  source.includes('formatSchoolOption'),
  'major view should format school options with a readable label'
)
