const assert = require('assert')
const fs = require('fs')
const path = require('path')

const apiPath = path.resolve(__dirname, '../src/api/dict.js')
const source = fs.readFileSync(apiPath, 'utf8')

assert(
  source.indexOf('export function getH5Dicts') !== -1,
  'H5 应提供 getH5Dicts 字典 API'
)
assert(
  source.indexOf("/h5/admission/dicts/") !== -1,
  'H5 字典 API 应调用独立的 H5 字典接口'
)

console.log('h5-dict-api tests passed')
