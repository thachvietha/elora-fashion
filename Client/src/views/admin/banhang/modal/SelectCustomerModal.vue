<script setup lang="ts">
import { ref, watch, h } from 'vue'
import {
  NModal,
  NInput,
  NButton,
  NDataTable,
  NPagination,
  NSelect,
  NTooltip,
  NIcon,
  useMessage,
} from 'naive-ui'
import { SearchOutline } from '@vicons/ionicons5'
import { getAllKhachHangBanHang } from '@/service/api/admin/banhang'

const props = defineProps<{ show: boolean }>()
const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
  (e: 'selected', customer: any): void
}>()

const message = useMessage()
const loading = ref(false)
const searchKey = ref('')
const data = ref<any[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalItems = ref(0)

const columns = [
  {
    title: 'STT',
    key: 'stt',
    width: 60,
    align: 'center' as const,
    render: (_: any, index: number) => (currentPage.value - 1) * pageSize.value + index + 1,
  },
  { title: 'Tên khách hàng', key: 'hoVaTen' },
  { title: 'Số điện thoại', key: 'soDienThoai' },
  {
    title: 'Hành động',
    key: 'actions',
    width: 100,
    align: 'center' as const,
    render(row: any) {
      return h(
        NButton,
        {
          size: 'small',
          style: 'background-color: #A88148; border: none; color: white; border-radius: 6px;',
          onClick: () => handleSelect(row)
        },
        { default: () => 'Chọn' }
      )
    }
  }
]

async function fetchData(page: number = currentPage.value) {
  loading.value = true
  currentPage.value = page
  try {
    const res = await getAllKhachHangBanHang({
      page: currentPage.value,
      size: pageSize.value,
      tenOrSdt: searchKey.value
    })
    data.value = res.items
    totalItems.value = res.totalItems
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tải danh sách khách hàng')
  } finally {
    loading.value = false
  }
}

function handleReset() {
  searchKey.value = ''
  currentPage.value = 1
  fetchData(1)
}

function handleSearch() {
  currentPage.value = 1
  fetchData(1)
}

function handleSelect(customer: any) {
  emit('selected', customer)
  handleClose()
}

function handleClose() {
  emit('update:show', false)
}

watch(
  () => props.show,
  (val) => {
    if (val) {
      searchKey.value = ''
      currentPage.value = 1
      fetchData(1)
    }
  }
)

let searchTimeout: ReturnType<typeof setTimeout> | undefined;
watch(searchKey, () => {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    handleSearch();
  }, 300);
});
</script>

<template>
  <n-modal
    :show="show"
    @update:show="$emit('update:show', $event)"
    preset="card"
    title="Chọn khách hàng"
    style="width: 820px; border-radius: 20px"
    :mask-closable="true"
    @close="handleClose"
    class="shadow-2xl"
  >
    <!-- Bộ lọc -->
    <div class="mb-4 flex gap-3">
      <n-input
        v-model:value="searchKey"
        placeholder="Tìm kiếm theo tên hoặc số điện thoại..."
        clearable
  
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <n-icon :component="SearchOutline" />
        </template>
      </n-input>

      <!-- Nút Reset giống màn Hóa Đơn -->
      <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
        <template #trigger>
          <n-button
            color="#A88148"
            style="padding: 0 14px; border-radius: 4px; height: 34px;"
            @click="handleReset"
          >
            <template #icon>
              <icon-park-outline-refresh style="color: white;" />
            </template>
          </n-button>
        </template>
        <span>Làm mới bộ lọc</span>
      </n-tooltip>
    </div>

    <!-- Bảng -->
    <n-data-table
      :columns="columns"
      :data="data"
      :loading="loading"
      size="small"
      bordered
      striped
    />

    <!-- Footer: tổng + phân trang -->
    <div class="flex items-center justify-between w-full mt-3 px-1">
      <span class="text-sm text-gray-500">Tổng <span class="font-semibold text-gray-700">{{ totalItems }}</span> khách hàng</span>
      <n-pagination
        v-model:page="currentPage"
        :page-count="Math.ceil(totalItems / pageSize)"
        :page-size="pageSize"
        :page-slot="5"
        :show-size-picker="false"
        @update:page="fetchData"
      />
      <n-select
        v-model:value="pageSize"
        :options="[
          { label: '5 / trang', value: 5 },
          { label: '10 / trang', value: 10 },
          { label: '20 / trang', value: 20 },
        ]"
        size="small"
        style="width: 120px;"
        @update:value="(s: number) => { pageSize = s; fetchData(1) }"
      />
    </div>
  </n-modal>
</template>
