const assert = require('assert')
const fs = require('fs')
const path = require('path')

const schoolViewPath = path.join(__dirname, '..', 'src', 'views', 'admission', 'school', 'index.vue')
const source = fs.readFileSync(schoolViewPath, 'utf8')

const moneyFields = [
  { label: '最低学费', prop: 'tuitionMin', model: 'form.tuitionMin' },
  { label: '最高学费', prop: 'tuitionMax', model: 'form.tuitionMax' },
  { label: '返佣金额', prop: 'commissionAmount', model: 'form.commissionAmount' }
]

for (const field of moneyFields) {
  const compactPattern = new RegExp(`<el-col :span="8">\\s*<el-form-item label="${field.label}" prop="${field.prop}">`, 's')
  assert(
    !compactPattern.test(source),
    `${field.label} should not use the cramped one-third dialog layout`
  )

  const comfortablePattern = new RegExp(
    `<el-col :span="12">\\s*<el-form-item label="${field.label}" prop="${field.prop}">\\s*<el-input-number[^>]*v-model="${field.model}"[^>]*style="width: 100%"`,
    's'
  )
  assert(
    comfortablePattern.test(source),
    `${field.label} should use a half-width column and a full-width input-number`
  )
}
