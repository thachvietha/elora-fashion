<script setup lang="ts">
interface Props {
  visible: boolean
  type?: ModalType
  modalData?: any
}
const { visible, type = 'add', modalData = null } = defineProps<Props>()

const emit = defineEmits<Emits>()
const defaultFormModal: Entity.User = {
  id: undefined,
  userName: '',
  age: 0,
  gender: 1,
  email: '',
  role: [],
  status: 1,
}

const formModel = ref({ ...defaultFormModal })
const formRef = ref()

interface Emits {
  (e: 'update:visible', visible: boolean): void
  (e: 'success'): void
}

const modalVisible = computed({
  get() {
    return visible
  },
  set(visible) {
    closeModal(visible)
  },
})

function closeModal(visible = false) {
  emit('update:visible', visible)
}

type ModalType = 'add' | 'edit'
const title = computed(() => {
  const titles: Record<ModalType, string> = {
    add: '添加用户',
    edit: '编辑用户',
  }
  return titles[type]
})

function UpdateFormModelByModalType() {
  const handlers = {
    add: () => {
      formModel.value = { ...defaultFormModal }
    },
    edit: () => {
      if (modalData) formModel.value = { ...modalData }
    },
  }
  handlers[type]()
}

watch(
  () => visible,
  (newValue) => {
    if (newValue) UpdateFormModelByModalType()
  }
)

// Fake submit function
async function handleSubmit() {
  formRef.value?.validate(async (errors) => {
    if (!errors) {
      try {
        // Simulate API call delay
        await new Promise((resolve) => setTimeout(resolve, 500))

        // Fake success response
        const success = Math.random() > 0.1 // 90% success rate

        if (success) {
          window.$message.success(type === 'add' ? '添加成功' : '编辑成功')
          emit('success')
          closeModal()
        } else {
          window.$message.error('操作失败，请重试')
        }
      } catch (error) {
        window.$message.error('网络错误，请检查连接')
      }
    }
  })
}

// Form validation rules
const rules = {
  userName: [
    {
      required: true,
      message: '请输入用户名',
      trigger: ['blur', 'input'],
    },
    {
      min: 2,
      max: 20,
      message: '用户名长度在 2 到 20 个字符',
      trigger: ['blur', 'input'],
    },
  ],
  age: [
    {
      type: 'number',
      min: 0,
      max: 150,
      message: '年龄必须在 0-150 之间',
      trigger: ['blur'],
    },
  ],
  email: [
    {
      required: true,
      message: '请输入邮箱',
      trigger: ['blur', 'input'],
    },
    {
      pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
      message: '请输入正确的邮箱格式',
      trigger: ['blur', 'input'],
    },
  ],
}
</script>

<template>
  <n-modal
    v-model:show="modalVisible"
    :mask-closable="false"
    preset="card"
    :title="title"
    class="w-700px"
    :segmented="{
      content: true,
      action: true,
    }"
  >
    <n-form
      ref="formRef"
      label-placement="left"
      :model="formModel"
      label-align="left"
      :label-width="80"
      :rules="rules"
    >
      <n-grid :cols="24" :x-gap="18">
        <n-form-item-grid-item :span="12" label="用户名" path="userName">
          <n-input v-model:value="formModel.userName" placeholder="请输入用户名" />
        </n-form-item-grid-item>
        <n-form-item-grid-item :span="12" label="年龄" path="age">
          <n-input-number
            v-model:value="formModel.age"
            placeholder="请输入年龄"
            :min="0"
            :max="150"
            clearable
          />
        </n-form-item-grid-item>
        <n-form-item-grid-item :span="12" label="性别" path="gender">
          <n-radio-group v-model:value="formModel.gender">
            <n-space>
              <n-radio :value="1"> 男 </n-radio>
              <n-radio :value="0"> 女 </n-radio>
            </n-space>
          </n-radio-group>
        </n-form-item-grid-item>
        <n-form-item-grid-item :span="12" label="邮箱" path="email">
          <n-input v-model:value="formModel.email" placeholder="请输入邮箱" />
        </n-form-item-grid-item>
        <n-form-item-grid-item :span="24" label="角色" path="role">
          <n-select
            v-model:value="formModel.role"
            multiple
            placeholder="请选择角色"
            :options="[
              { label: '管理员', value: 'admin' },
              { label: '编辑员', value: 'editor' },
              { label: '查看员', value: 'viewer' },
              { label: '操作员', value: 'operator' },
            ]"
          />
        </n-form-item-grid-item>
      </n-grid>
    </n-form>
    <template #action>
      <n-space justify="center">
        <n-button @click="closeModal()"> 取消 </n-button>
        <n-button type="primary" @click="handleSubmit" :loading="false"> 提交 </n-button>
      </n-space>
    </template>
  </n-modal>
</template>

<style scoped>
:deep(.n-modal) {
  width: 700px;
  max-width: 90vw;
}
</style>
