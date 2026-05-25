const assert = require('assert')
const fs = require('fs')
const path = require('path')

const viewPath = path.resolve(__dirname, '../src/views/admission/referrer/index.vue')
const source = fs.readFileSync(viewPath, 'utf8')

assert(
  /v-model="form\.promoCode"[\s\S]*disabled/.test(source),
  '介绍人表单中的推广码应只读展示'
)
assert(
  source.indexOf('delete data.promoCode') !== -1,
  '提交介绍人表单时不应把前端 promoCode 作为可写字段提交'
)

console.log('referrer-promo-code-form tests passed')
