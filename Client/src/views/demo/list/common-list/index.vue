<script setup lang="tsx">
import type { DataTableColumns, FormInst } from 'naive-ui'
import { Gender } from '@/constants'
import { useBoolean } from '@/hooks'
import { NButton, NPopconfirm, NSpace, NSwitch, NTag, NSelect } from 'naive-ui'
import TableModal from './components/TableModal.vue'

// Fake data types
interface User {
  id: number
  userName: string
  age: number
  gender: 0 | 1
  email: string
  status: 0 | 1
  role?: string[]
  address?: string
  phone?: string
  createTime?: string
}

const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const { bool: visible, setTrue: openModal } = useBoolean(false)

const initialModel = {
  condition_1: '',
  condition_2: '',
  condition_3: '',
  condition_4: '',
}
const model = ref({ ...initialModel })

const formRef = ref<FormInst | null>()

// Fake data for table
const generateFakeData = (count: number): User[] => {
  const firstNames = ['张', '李', '王', '赵', '陈', '刘', '杨', '黄', '周', '吴']
  const lastNames = ['明', '伟', '芳', '秀英', '娜', '勇', '军', '磊', '强', '娟']
  const domains = ['gmail.com', 'qq.com', '163.com', '126.com', 'foxmail.com', 'outlook.com']

  return Array.from({ length: count }, (_, index) => {
    const firstName = firstNames[Math.floor(Math.random() * firstNames.length)]
    const lastName = lastNames[Math.floor(Math.random() * lastNames.length)]
    const gender = Math.random() > 0.5 ? 1 : (0 as 0 | 1)

    return {
      id: index + 1,
      userName: `${firstName}${lastName}`,
      age: Math.floor(Math.random() * 50) + 18,
      gender,
      email: `${firstName.toLowerCase()}${lastName.toLowerCase()}${index}@${domains[Math.floor(Math.random() * domains.length)]}`,
      status: Math.random() > 0.2 ? 1 : (0 as 0 | 1),
      role: ['admin', 'editor', 'viewer'].slice(0, Math.floor(Math.random() * 3) + 1),
      address: ['北京市', '上海市', '广州市', '深圳市', '杭州市'][Math.floor(Math.random() * 5)],
      phone: `138${Math.floor(Math.random() * 100000000)
        .toString()
        .padStart(8, '0')}`,
      createTime: `2024-${String(Math.floor(Math.random() * 12) + 1).padStart(2, '0')}-${String(Math.floor(Math.random() * 28) + 1).padStart(2, '0')}`,
    }
  })
}

// Fake API function
const fetchUserPage = async () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve({
        code: 200,
        message: 'success',
        data: {
          list: generateFakeData(25),
          total: 100,
          page: 1,
          pageSize: 25,
        },
      })
    }, 800)
  })
}

function sendMail(id?: number) {
  window.$message.success(`删除用户id:${id}`)
  // Remove from listData
  const index = listData.value.findIndex((item) => item.id === id)
  if (index > -1) {
    listData.value.splice(index, 1)
  }
}

const columns: DataTableColumns<User> = [
  {
    title: 'ID',
    align: 'center',
    key: 'id',
    width: 80,
  },
  {
    title: '姓名',
    align: 'center',
    key: 'userName',
    sorter: (a, b) => a.userName.localeCompare(b.userName),
  },
  {
    title: '年龄',
    align: 'center',
    key: 'age',
    sorter: (a, b) => a.age - b.age,
  },
  {
    title: '性别',
    align: 'center',
    key: 'gender',
    render: (row) => {
      const tagType = {
        0: 'info',
        1: 'primary',
      } as const
      return <NTag type={tagType[row.gender]}>{row.gender === 1 ? '男' : '女'}</NTag>
    },
  },
  {
    title: '邮箱',
    align: 'center',
    key: 'email',
    ellipsis: {
      tooltip: true,
    },
  },
  {
    title: '角色',
    align: 'center',
    key: 'role',
    render: (row) => {
      return (
        <NSpace justify="center" size="small">
          {(row.role || []).map((role) => (
            <NTag size="small" type="success">
              {role === 'admin'
                ? '管理员'
                : role === 'editor'
                  ? '编辑员'
                  : role === 'viewer'
                    ? '查看员'
                    : '操作员'}
            </NTag>
          ))}
        </NSpace>
      )
    },
  },
  {
    title: '状态',
    align: 'center',
    key: 'status',
    width: 100,
    render: (row) => {
      return (
        <NSwitch
          value={row.status}
          checked-value={1}
          unchecked-value={0}
          onUpdateValue={(value: 0 | 1) => handleUpdateDisabled(value, row.id)}
        >
          {{ checked: () => '启用', unchecked: () => '禁用' }}
        </NSwitch>
      )
    },
  },
  {
    title: '操作',
    align: 'center',
    key: 'actions',
    fixed: 'right',
    width: 180,
    render: (row) => {
      return (
        <NSpace justify="center">
          <NButton size="small" type="primary" onClick={() => handleEditTable(row)}>
            编辑
          </NButton>
          <NPopconfirm
            onPositiveClick={() => sendMail(row.id)}
            positive-text="确认"
            negative-text="取消"
          >
            {{
              default: () => '确认删除该用户？',
              trigger: () => (
                <NButton size="small" type="error">
                  删除
                </NButton>
              ),
            }}
          </NPopconfirm>
        </NSpace>
      )
    },
  },
]

const listData = ref<User[]>([])
const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50, 100],
  onChange: (page: number) => {
    pagination.page = page
    getUserList()
  },
  onUpdatePageSize: (pageSize: number) => {
    pagination.pageSize = pageSize
    pagination.page = 1
    getUserList()
  },
})

function handleUpdateDisabled(value: 0 | 1, id: number) {
  const index = listData.value.findIndex((item) => item.id === id)
  if (index > -1) {
    listData.value[index].status = value
    window.$message.success(value === 1 ? '已启用' : '已禁用')
  }
}

onMounted(() => {
  getUserList()
})

async function getUserList() {
  startLoading()
  try {
    const res = (await fetchUserPage()) as any
    listData.value = res.data.list
    pagination.itemCount = res.data.total
    pagination.page = res.data.page
    pagination.pageSize = res.data.pageSize
  } catch (error) {
    window.$message.error('获取数据失败')
  } finally {
    endLoading()
  }
}

function handleResetSearch() {
  model.value = { ...initialModel }
  pagination.page = 1
  getUserList()
}

// Handle search
function handleSearch() {
  pagination.page = 1
  getUserList()
}

// Modal logic
type ModalType = 'add' | 'edit'
const modalType = ref<ModalType>('add')
const editData = ref<User | null>(null)

function setModalType(type: ModalType) {
  modalType.value = type
}

function setEditData(data: User | null) {
  editData.value = data
}

function handleEditTable(row: User) {
  setEditData(row)
  setModalType('edit')
  openModal()
}

function handleAddTable() {
  setEditData(null)
  setModalType('add')
  openModal()
}

// Handle modal success
function handleModalSuccess() {
  window.$message.success('操作成功')
  getUserList()
}

// Fake export function
function handleExport() {
  window.$message.success('开始导出数据，请稍候...')
  setTimeout(() => {
    window.$message.success('导出成功，已开始下载')
  }, 1500)
}

// Fake import function
function handleImport() {
  window.$message.info('请选择要导入的文件')
}
</script>

<template>
  <NSpace vertical size="large">
    <n-card>
      <n-form ref="formRef" :model="model" label-placement="left" inline :show-feedback="false">
        <n-flex>
          <n-form-item label="姓名" path="condition_1">
            <n-input v-model:value="model.condition_1" placeholder="请输入姓名" />
          </n-form-item>
          <n-form-item label="年龄" path="condition_2">
            <n-input-number
              v-model:value="model.condition_2"
              placeholder="请输入年龄"
              :min="0"
              :max="150"
              clearable
            />
          </n-form-item>
          <n-form-item label="性别" path="condition_3">
            <n-select
              v-model:value="model.condition_3"
              placeholder="请选择性别"
              :options="[
                { label: '全部', value: '' },
                { label: '男', value: '1' },
                { label: '女', value: '0' },
              ]"
              clearable
            />
          </n-form-item>
          <n-form-item label="邮箱" path="condition_4">
            <n-input v-model:value="model.condition_4" placeholder="请输入邮箱" />
          </n-form-item>
          <n-flex class="ml-auto">
            <NButton type="primary" @click="handleSearch">
              <template #icon>
                <icon-park-outline-search />
              </template>
              搜索
            </NButton>
            <NButton strong secondary @click="handleResetSearch">
              <template #icon>
                <icon-park-outline-redo />
              </template>
              重置
            </NButton>
          </n-flex>
        </n-flex>
      </n-form>
    </n-card>
    <n-card>
      <NSpace vertical size="large">
        <div class="flex gap-4">
          <NButton type="primary" @click="handleAddTable">
            <template #icon>
              <icon-park-outline-add-one />
            </template>
            新建用户
          </NButton>
          <NButton strong secondary @click="handleImport">
            <template #icon>
              <icon-park-outline-afferent />
            </template>
            批量导入
          </NButton>
          <NButton strong secondary @click="handleExport" class="ml-auto">
            <template #icon>
              <icon-park-outline-download />
            </template>
            导出数据
          </NButton>
        </div>
        <n-data-table
          :columns="columns"
          :data="listData"
          :loading="loading"
          :pagination="pagination"
          :scroll-x="1200"
          striped
          :bordered="false"
        />
        <TableModal
          v-model:visible="visible"
          :type="modalType"
          :modal-data="editData"
          @success="handleModalSuccess"
        />
      </NSpace>
    </n-card>
  </NSpace>
</template>

<style scoped>
.ml-auto {
  margin-left: auto;
}

.flex {
  display: flex;
}

.gap-4 {
  gap: 1rem;
}
</style>
