const assert = require('assert')
const fs = require('fs')
const path = require('path')

const root = path.join(__dirname, '..', '..')
const schoolView = fs.readFileSync(path.join(root, 'ruoyi-ui', 'src', 'views', 'admission', 'school', 'index.vue'), 'utf8')
const studentView = fs.readFileSync(path.join(root, 'ruoyi-ui', 'src', 'views', 'admission', 'student', 'index.vue'), 'utf8')
const sqlPath = path.join(root, 'sql', 'admission_ganzhou_district_20260525.sql')

assert(
  fs.existsSync(sqlPath),
  'district dictionary SQL script should exist'
)

const districtSql = fs.readFileSync(sqlPath, 'utf8')
const districts = [
  '章贡区',
  '南康区',
  '赣县区',
  '信丰县',
  '大余县',
  '上犹县',
  '崇义县',
  '安远县',
  '定南县',
  '全南县',
  '宁都县',
  '于都县',
  '兴国县',
  '会昌县',
  '寻乌县',
  '石城县',
  '瑞金市',
  '龙南市'
]

assert(
  schoolView.includes("'adm_ganzhou_district'") && studentView.includes("'adm_ganzhou_district'"),
  'school and student views should load adm_ganzhou_district dictionary'
)

assert(
  !schoolView.includes('<el-input v-model="queryParams.district"') &&
    !schoolView.includes('<el-input v-model="form.district"') &&
    !studentView.includes('<el-input v-model="form.district"'),
  'district fields should not use manual text inputs'
)

assert(
  schoolView.includes('v-model="queryParams.district"') &&
    schoolView.includes('v-model="form.district"') &&
    studentView.includes('v-model="form.district"'),
  'district fields should remain bound to district models'
)

assert(
  schoolView.includes('dict.type.adm_ganzhou_district') &&
    studentView.includes('dict.type.adm_ganzhou_district'),
  'district selects should render adm_ganzhou_district options'
)

assert(
  districtSql.includes("'adm_ganzhou_district'"),
  'district SQL should create adm_ganzhou_district dictionary'
)

for (const district of districts) {
  assert(
    districtSql.includes(`'${district}'`),
    `district SQL should include ${district}`
  )
}
