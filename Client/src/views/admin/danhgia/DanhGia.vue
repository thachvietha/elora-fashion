<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch, h } from 'vue'
import dayjs from 'dayjs'
import type { DataTableColumns } from 'naive-ui'
import {
  NButton,
  NCard,
  NDataTable,
  NIcon,
  NInput,
  NPagination,
  NSelect,
  NSpace,
  NTag,
  NModal,
  NForm,
  NFormItem,
  NImage,
  NTooltip,
  NGrid,
  NFormItemGi,
} from 'naive-ui'
import { Reset, View, TrashCan } from '@vicons/carbon'
import {
  getAdminDanhSachDanhGia,
  getAdminDanhGiaDetail,
  suaTrangThaiDanhGia,
  phanHoiDanhGia,
  xoaDanhGia,
  getThongKeTrangThai,
  getAdminDanhSachDanhGiaAi,
  type AdminDanhGiaResponse,
  type AdminDanhGiaAiResponse,
} from '@/service/api/admin/danhgia'
import { useAuthStore } from '@/store'

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.userRole === 'ADMIN')

const loading = ref(false)
const tableData = ref<AdminDanhGiaResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const activeManagementTab = ref<'product' | 'ai'>('product')
const aiLoading = ref(false)
const aiTableData = ref<AdminDanhGiaAiResponse[]>([])
const aiTotalItems = ref(0)
const aiCurrentPage = ref(1)
const aiPageSize = ref(5)
const aiFilters = reactive({
  keyword: '',
  soSao: null as number | null,
})

const filters = reactive({
  keyword: '',
  trangThai: null as string | null,
  aiKetQua: null as string | null,
  soSao: null as number | null,
})

// Tabs for status filter
const activeTab = ref<string | null>(null)
const tabs = [
  { label: 'Tất cả', value: null },
  { label: 'Hiển thị', value: 'HIEN_THI' },
  { label: 'Chờ duyệt', value: 'CHO_DUYET' },
  { label: 'Đã ẩn', value: 'AN' },
]

const statusCounts = ref({
  HIEN_THI: 0,
  AN: 0,
  CHO_DUYET: 0,
})

// Modal states
const showDetailModal = ref(false)
const showReplyModal = ref(false)
const selectedReview = ref<AdminDanhGiaResponse | null>(null)
const replyContent = ref('')

// Options
const aiKetQuaOptions = [
  { label: 'Tất cả', value: null },
  { label: 'OK', value: 'OK' },
  { label: 'BAD', value: 'BAD' },
  { label: 'SPAM', value: 'SPAM' },
]

const soSaoOptions = [
  { label: 'Tất cả', value: null },
  { label: '5 sao', value: 5 },
  { label: '4 sao', value: 4 },
  { label: '3 sao', value: 3 },
  { label: '2 sao', value: 2 },
  { label: '1 sao', value: 1 },
]

function renderStars(count: number) {
  return '★'.repeat(count) + '☆'.repeat(5 - count)
}

function formatDate(timestamp: number) {
  return dayjs(timestamp).format('DD/MM/YYYY HH:mm')
}

function getTrangThaiTag(trangThai: string) {
  const map: Record<string, { type: any; label: string }> = {
    HIEN_THI: { type: 'success', label: 'Hiển thị' },
    AN: { type: 'error', label: 'Đã ẩn' },
    CHO_DUYET: { type: 'warning', label: 'Chờ duyệt' },
  }
  return map[trangThai] || { type: 'default', label: trangThai }
}

function getAiKetQuaTag(aiKetQua: string | null) {
  if (!aiKetQua) return null
  const map: Record<string, { type: any; label: string }> = {
    OK: { type: 'success', label: 'OK' },
    BAD: { type: 'error', label: 'BAD' },
    SPAM: { type: 'warning', label: 'SPAM' },
  }
  return map[aiKetQua] || { type: 'default', label: aiKetQua }
}

const columns: DataTableColumns<AdminDanhGiaResponse> = [
  {
    title: 'STT',
    key: 'index',
    align: 'center',
    width: 80,
    render: (_, index) => {
      return (currentPage.value - 1) * pageSize.value + index + 1
    },
  },
  {
    title: 'Sản phẩm',
    key: 'tenSanPham',
    align: 'center',
    minWidth: 200,
    ellipsis: { tooltip: true },
  },
  {
    title: 'Khách hàng',
    key: 'tenKhachHang',
    align: 'center',
    width: 180,
    render: (row) => {
      return h('div', { style: 'display: flex; flex-direction: column; gap: 2px;' }, [
        h('div', { style: 'font-weight: 500;' }, row.tenKhachHang),
        h('div', { style: 'font-size: 11px; color: #999;' }, row.emailKhachHang)
      ])
    },
  },
  {
    title: 'Đánh giá',
    key: 'soSao',
    align: 'center',
    width: 120,
    render: (row) => {
      return h('span', { style: 'color: #fbbf24; font-size: 14px;' }, renderStars(row.soSao))
    },
  },
  {
    title: 'Nội dung',
    key: 'noiDung',
    align: 'center',
    minWidth: 220,
    ellipsis: { tooltip: true },
  },
  {
    title: 'AI',
    key: 'aiKetQua',
    align: 'center',
    width: 100,
    render: (row) => {
      const tag = getAiKetQuaTag(row.aiKetQua)
      if (!tag) return h('span', { style: 'color: #999;' }, '--')
      return h(NTag, { type: tag.type, size: 'small', round: true, bordered: false }, { default: () => tag.label })
    },
  },
  {
    title: 'Trạng thái',
    key: 'trangThaiDanhGia',
    align: 'center',
    width: 130,
    render: (row) => {
      const tag = getTrangThaiTag(row.trangThaiDanhGia)
      return h(NTag, { type: tag.type, size: 'small', round: true, bordered: false }, { default: () => tag.label })
    },
  },
  {
    title: 'Ngày tạo',
    key: 'ngayTao',
    align: 'center',
    width: 140,
    render: (row) => formatDate(row.ngayTao),
  },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    width: 140,
    render: (row) => {
      return h(NSpace, { justify: 'center', align: 'center', size: 'small' }, {
        default: () => [
          h(NTooltip, { trigger: 'hover', style: '--n-color: #A88148; background-color: #A88148; color: white;' }, {
            trigger: () => h(NButton, {
              size: 'medium',
              style: 'background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;',
              onClick: () => handleViewDetail(row.id)
            }, {
              default: () => h(NIcon, { component: View, size: 18, color: '#A88148' })
            }),
            default: () => 'Xem chi tiết'
          }),
          isAdmin.value ? h(NTooltip, { trigger: 'hover', style: '--n-color: #e53e3e; background-color: #e53e3e; color: white;' }, {
            trigger: () => h(NButton, {
              size: 'medium',
              style: 'background:#fee;padding:6px 10px;border:none;border-radius:8px;',
              onClick: () => handleDelete(row.id)
            }, {
              default: () => h(NIcon, { component: TrashCan, size: 18, color: '#e53e3e' })
            }),
            default: () => 'Xoá'
          }) : null
        ]
      })
    },
  },
]

const aiColumns: DataTableColumns<AdminDanhGiaAiResponse> = [
  {
    title: 'STT',
    key: 'index',
    align: 'center',
    width: 80,
    render: (_, index) => (aiCurrentPage.value - 1) * aiPageSize.value + index + 1,
  },
  {
    title: 'Khách hàng',
    key: 'tenKhachHang',
    align: 'center',
    minWidth: 190,
    render: row => h('div', { style: 'display:flex;flex-direction:column;align-items:center;gap:2px' }, [
      h('strong', {}, row.tenKhachHang || 'Khách hàng'),
      h('span', { style: 'font-size:11px;color:#999' }, row.emailKhachHang || '--'),
    ]),
  },
  {
    title: 'Số sao đánh giá',
    key: 'soSao',
    align: 'center',
    width: 140,
    render: row => h('span', { style: 'color:#fbbf24;font-size:16px' }, renderStars(row.soSao)),
  },
  {
    title: 'Nhận xét',
    key: 'nhanXet',
    align: 'center',
    minWidth: 260,
    ellipsis: { tooltip: true },
    render: row => row.nhanXet || 'Không có nhận xét',
  },
  {
    title: 'Bắt đầu phiên',
    key: 'thoiGianBatDau',
    align: 'center',
    width: 160,
    render: row => row.thoiGianBatDau ? formatDate(row.thoiGianBatDau) : '--',
  },
  {
    title: 'Ngày đánh giá',
    key: 'ngayDanhGia',
    align: 'center',
    width: 160,
    render: row => formatDate(row.ngayDanhGia),
  },
]

async function fetchAiData(page = 1) {
  aiLoading.value = true
  try {
    const params: any = { page: page - 1, size: aiPageSize.value }
    if (aiFilters.keyword.trim()) params.keyword = aiFilters.keyword.trim()
    if (aiFilters.soSao) params.soSao = aiFilters.soSao
    const res = await getAdminDanhSachDanhGiaAi(params)
    aiTableData.value = res.items
    aiTotalItems.value = res.totalItems
    aiCurrentPage.value = page
  } catch (error: any) {
    aiTableData.value = []
    window.$message?.error(error.message || 'Không thể tải danh sách đánh giá AI')
  } finally {
    aiLoading.value = false
  }
}

function handleAiReset() {
  aiFilters.keyword = ''
  aiFilters.soSao = null
  fetchAiData(1)
}

function buildQueryParams(page?: number) {
  const params: any = {}
  if (page) {
    params.page = page - 1 // Backend use 0-indexed
    params.size = pageSize.value
  }
  if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
  if (activeTab.value) params.trangThai = activeTab.value
  if (filters.aiKetQua) params.aiKetQua = filters.aiKetQua
  if (filters.soSao) params.soSao = filters.soSao
  return params
}

async function fetchData(page = 1) {
  loading.value = true
  try {
    const res = await getAdminDanhSachDanhGia(buildQueryParams(page))
    tableData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = page
    fetchStatusCounts()
  } catch (error: any) {
    tableData.value = []
    window.$message?.error(error.message || 'Không thể tải danh sách đánh giá')
  } finally {
    loading.value = false
  }
}

async function fetchStatusCounts() {
  try {
    const res = await getThongKeTrangThai()
    statusCounts.value = res
  } catch (error) {
    console.error('Lỗi lấy số lượng trạng thái:', error)
  }
}

function getStatusCount(value: string | null) {
  if (value === null) {
    return (
      statusCounts.value.HIEN_THI +
      statusCounts.value.AN +
      statusCounts.value.CHO_DUYET
    )
  }
  return statusCounts.value[value as keyof typeof statusCounts.value] || 0
}

async function handleViewDetail(id: string) {
  try {
    const data = await getAdminDanhGiaDetail(id)
    selectedReview.value = data
    showDetailModal.value = true
  } catch (error: any) {
    window.$message?.error(error.message || 'Không thể tải chi tiết')
  }
}

async function handleChangeTrangThai(trangThai: string) {
  if (!selectedReview.value) return
  
  try {
    await suaTrangThaiDanhGia(selectedReview.value.id, { trangThai })
    window.$message?.success('Cập nhật trạng thái thành công')
    showDetailModal.value = false
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message?.error(error.message || 'Cập nhật thất bại')
  }
}

function handleShowReply() {
  if (!selectedReview.value) return
  replyContent.value = selectedReview.value.phanHoiAdmin || ''
  showReplyModal.value = true
}

async function handleSubmitReply() {
  if (!selectedReview.value || !replyContent.value.trim()) {
    window.$message?.warning('Vui lòng nhập nội dung phản hồi')
    return
  }
  
  try {
    await phanHoiDanhGia(selectedReview.value.id, {
      phanHoiAdmin: replyContent.value.trim(),
    })
    window.$message?.success('Phản hồi thành công')
    showReplyModal.value = false
    
    // Reload detail
    const updated = await getAdminDanhGiaDetail(selectedReview.value.id)
    selectedReview.value = updated
  } catch (error: any) {
    window.$message?.error(error.message || 'Phản hồi thất bại')
  }
}

async function handleDelete(id: string) {
  window.$dialog?.warning({
    title: 'Xác nhận xoá',
    content: 'Bạn có chắc muốn xoá đánh giá này? Hành động này không thể hoàn tác.',
    positiveText: 'Xoá',
    negativeText: 'Huỷ',
    onPositiveClick: async () => {
      try {
        await xoaDanhGia(id)
        window.$message?.success('Xoá thành công')
        fetchData(currentPage.value)
      } catch (error: any) {
        window.$message?.error(error.message || 'Xoá thất bại')
      }
    },
  })
}

function handleReset() {
  filters.keyword = ''
  filters.aiKetQua = null
  filters.soSao = null
  activeTab.value = null
  fetchData(1)
}

watch(
  () => [filters.keyword, filters.aiKetQua, filters.soSao, activeTab.value],
  () => {
    fetchData(1)
  }
)

watch(
  () => [aiFilters.keyword, aiFilters.soSao],
  () => {
    if (activeManagementTab.value === 'ai') fetchAiData(1)
  }
)

watch(activeManagementTab, (tab) => {
  if (tab === 'ai') fetchAiData(1)
})

onMounted(() => {
  fetchData(1)
})
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <NSpace vertical size="large">
      <!-- Top Title -->
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý đánh giá
        </h1>
        <div class="flex gap-3 mt-4">
          <NButton
            :color="activeManagementTab === 'product' ? '#A88148' : undefined"
            :secondary="activeManagementTab !== 'product'"
            round
            @click="activeManagementTab = 'product'"
          >
            Quản lý đánh giá sản phẩm
          </NButton>
          <NButton
            :color="activeManagementTab === 'ai' ? '#A88148' : undefined"
            :secondary="activeManagementTab !== 'ai'"
            round
            @click="activeManagementTab = 'ai'"
          >
            Quản lý đánh giá phiên chat
          </NButton>
        </div>
      </div>

      <template v-if="activeManagementTab === 'product'">
      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm :model="filters" label-placement="top" :show-feedback="false">
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="8" label="Từ khóa">
              <NInput
                v-model:value="filters.keyword"
                clearable
                placeholder="Tìm theo sản phẩm, khách hàng..."
              />
            </NFormItemGi>

            <NFormItemGi :span="8" label="AI kết quả">
              <NSelect
                v-model:value="filters.aiKetQua"
                :options="aiKetQuaOptions"
                clearable
                placeholder="Tất cả"
              />
            </NFormItemGi>

            <NFormItemGi :span="7" label="Số sao">
              <NSelect
                v-model:value="filters.soSao"
                :options="soSaoOptions"
                clearable
                placeholder="Tất cả"
              />
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                      @click="handleReset"
                    >
                      <template #icon>
                        <NIcon><Reset /></NIcon>
                      </template>
                    </NButton>
                  </template>
                  <span>Làm mới bộ lọc</span>
                </NTooltip>
              </div>
            </NFormItemGi>
          </NGrid>
        </NForm>
      </NCard>

      <!-- Table Card -->
      <NCard class="shadow-sm border-none rounded-xl">
        <div class="mb-6 flex items-start gap-3 flex-col">
          <div class="flex items-center gap-2 w-full">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
              <icon-park-outline-star />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">
                Danh sách đánh giá
              </h2>
              <p class="text-xs text-gray-500 m-0">
                Lọc nhanh theo trạng thái
              </p>
            </div>
          </div>

          <div class="flex flex-wrap items-center w-full gap-3 mt-2">
            <!-- Tabs -->
            <button
              v-for="tab in tabs"
              :key="tab.value || 'all'"
              class="px-5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 border cursor-pointer relative"
              :class="activeTab === tab.value ? 'bg-[#A88148] text-white border-[#A88148] shadow-md' : 'bg-white text-gray-500 border-gray-200 hover:border-gray-300'"
              @click="activeTab = tab.value"
            >
              {{ tab.label }}
              <span
                v-if="getStatusCount(tab.value) > 0"
                class="absolute -top-1.5 -right-1.5 flex items-center justify-center min-w-[18px] h-[18px] px-1 text-[10px] font-bold text-white bg-[#A88148] rounded-full shadow-sm z-10"
              >
                {{ getStatusCount(tab.value) }}
              </span>
            </button>
          </div>
        </div>

        <NSpace vertical size="large">
          <NDataTable
            :columns="columns"
            :data="tableData"
            :loading="loading"
            bordered
            striped
            size="small"
          />

          <div class="flex items-center justify-between w-full">
            <!-- Trái: tổng số -->
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} đánh giá</span>

            <!-- Giữa: số trang -->
            <NPagination
              v-model:page="currentPage"
              :page-count="Math.ceil(totalItems / pageSize)"
              :page-size="pageSize"
              :page-slot="7"
              :show-size-picker="false"
              @update:page="fetchData"
            />

            <!-- Phải: chọn số phần tử / trang -->
            <NSelect
              v-model:value="pageSize"
              :options="[
                { label: '5 / trang', value: 5 },
                { label: '10 / trang', value: 10 },
                { label: '20 / trang', value: 20 },
                { label: '30 / trang', value: 30 },
                { label: '50 / trang', value: 50 },
              ]"
              size="small"
              style="width: 120px;"
              @update:value="(size: number) => { pageSize = size; fetchData(1) }"
            />
          </div>
        </NSpace>
      </NCard>
      </template>

      <template v-else>
        <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
          <NForm :model="aiFilters" label-placement="top" :show-feedback="false">
            <NGrid :cols="24" :x-gap="12" :y-gap="12">
              <NFormItemGi :span="15" label="Từ khóa">
                <NInput
                  v-model:value="aiFilters.keyword"
                  clearable
                  placeholder="Tìm theo khách hàng, email hoặc nhận xét..."
                />
              </NFormItemGi>
              <NFormItemGi :span="8" label="Số sao">
                <NSelect
                  v-model:value="aiFilters.soSao"
                  :options="soSaoOptions"
                  clearable
                  placeholder="Tất cả"
                />
              </NFormItemGi>
              <NFormItemGi :span="1" label=" ">
                <div style="display: flex; justify-content: flex-end; width: 100%;">
                  <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                    <template #trigger>
                      <NButton
                        color="#A88148"
                        style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                        @click="handleAiReset"
                      >
                        <template #icon>
                          <NIcon><Reset /></NIcon>
                        </template>
                      </NButton>
                    </template>
                    <span>Làm mới bộ lọc</span>
                  </NTooltip>
                </div>
              </NFormItemGi>
            </NGrid>
          </NForm>
        </NCard>

        <NCard class="shadow-sm border-none rounded-xl">
          <div class="mb-5 flex items-center gap-2">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
              <icon-park-outline-star />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">Danh sách đánh giá phiên chat</h2>
              <p class="text-xs text-gray-500 m-0">Phản hồi của khách hàng về phiên chat</p>
            </div>
          </div>
          <NSpace vertical size="large">
            <NDataTable
              :columns="aiColumns"
              :data="aiTableData"
              :loading="aiLoading"
              bordered
              striped
              size="small"
            />
            <div class="flex items-center justify-between w-full">
              <span class="text-sm text-gray-500">Tổng {{ aiTotalItems }} đánh giá</span>
              <NPagination
                v-model:page="aiCurrentPage"
                :page-count="Math.max(1, Math.ceil(aiTotalItems / aiPageSize))"
                :page-size="aiPageSize"
                @update:page="fetchAiData"
              />
              <NSelect
                v-model:value="aiPageSize"
                :options="[
                  { label: '5 / trang', value: 5 },
                  { label: '10 / trang', value: 10 },
                  { label: '20 / trang', value: 20 },
                  { label: '50 / trang', value: 50 },
                ]"
                size="small"
                style="width:120px"
                @update:value="() => fetchAiData(1)"
              />
            </div>
          </NSpace>
        </NCard>
      </template>
    </NSpace>

    <!-- Detail Modal -->
    <NModal
      v-model:show="showDetailModal"
      preset="card"
      title="Chi tiết đánh giá"
      style="width: 800px; max-height: 90vh; overflow: auto"
      :closable="true"
    >
      <div v-if="selectedReview" class="detail-content">
        <!-- Product & Customer Info -->
        <div class="info-grid">
          <div class="info-item">
            <strong>Sản phẩm:</strong>
            <span>{{ selectedReview.tenSanPham }}</span>
          </div>
          <div class="info-item">
            <strong>Khách hàng:</strong>
            <span>{{ selectedReview.tenKhachHang }}</span>
          </div>
          <div class="info-item">
            <strong>Email:</strong>
            <span>{{ selectedReview.emailKhachHang }}</span>
          </div>
          <div class="info-item">
            <strong>Đánh giá:</strong>
            <span style="color: #fbbf24; font-size: 16px">
              {{ renderStars(selectedReview.soSao) }}
            </span>
          </div>
        </div>

        <!-- Content -->
        <div class="content-section">
          <strong>Nội dung:</strong>
          <p class="review-content">{{ selectedReview.noiDung }}</p>
        </div>

        <!-- Images -->
        <div v-if="selectedReview.anhUrls && selectedReview.anhUrls.length > 0" class="images-section">
          <strong>Ảnh đính kèm:</strong>
          <div class="images-grid">
            <NImage
              v-for="(url, idx) in selectedReview.anhUrls"
              :key="idx"
              :src="url"
              width="120"
              height="120"
              object-fit="cover"
              style="border-radius: 8px"
            />
          </div>
        </div>

        <!-- AI Result -->
        <div class="ai-section">
          <div class="info-item">
            <strong>AI kết quả:</strong>
            <NTag v-if="selectedReview.aiKetQua" :type="getAiKetQuaTag(selectedReview.aiKetQua)?.type" size="small">
              {{ selectedReview.aiKetQua }}
            </NTag>
            <span v-else style="color: #999">--</span>
          </div>
          <div v-if="selectedReview.aiLyDo" class="info-item">
            <strong>Lý do:</strong>
            <span style="color: #e53e3e">{{ selectedReview.aiLyDo }}</span>
          </div>
        </div>

        <!-- Status -->
        <div class="status-section">
          <strong>Trạng thái:</strong>
          <NSpace>
            <NTag :type="getTrangThaiTag(selectedReview.trangThaiDanhGia).type">
              {{ getTrangThaiTag(selectedReview.trangThaiDanhGia).label }}
            </NTag>
            <NButton
              v-if="selectedReview.trangThaiDanhGia !== 'HIEN_THI'"
              size="small"
              type="success"
              @click="handleChangeTrangThai('HIEN_THI')"
            >
              Duyệt hiển thị
            </NButton>
            <NButton
              v-if="selectedReview.trangThaiDanhGia !== 'AN'"
              size="small"
              type="error"
              @click="handleChangeTrangThai('AN')"
            >
              Ẩn đi
            </NButton>
          </NSpace>
        </div>

        <!-- Admin Reply -->
        <div class="reply-section">
          <strong>Phản hồi của admin:</strong>
          <p v-if="selectedReview.phanHoiAdmin" class="admin-reply">
            {{ selectedReview.phanHoiAdmin }}
            <small style="color: #999; display: block; margin-top: 4px">
              {{ formatDate(selectedReview.ngayPhanHoi!) }}
            </small>
          </p>
          <p v-else style="color: #999; font-style: italic">Chưa có phản hồi</p>
          <NButton type="primary" @click="handleShowReply">
            {{ selectedReview.phanHoiAdmin ? 'Sửa phản hồi' : 'Thêm phản hồi' }}
          </NButton>
        </div>

        <!-- Timestamps -->
        <div class="timestamps">
          <small>Tạo: {{ formatDate(selectedReview.ngayTao) }}</small>
          <small>Cập nhật: {{ formatDate(selectedReview.ngayCapNhat) }}</small>
        </div>
      </div>
    </NModal>

    <!-- Reply Modal -->
    <NModal
      v-model:show="showReplyModal"
      preset="card"
      title="Phản hồi đánh giá"
      style="width: 600px"
      :closable="true"
    >
      <NForm>
        <NFormItem label="Nội dung phản hồi">
          <NInput
            v-model:value="replyContent"
            type="textarea"
            placeholder="Nhập nội dung phản hồi..."
            :rows="5"
            maxlength="500"
            show-count
          />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showReplyModal = false">Huỷ</NButton>
          <NButton type="primary" @click="handleSubmitReply">Gửi phản hồi</NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>

<style scoped>
:deep(.n-card-header__main) {
  font-size: 16px;
  font-weight: 600;
}

:deep(.n-form-item-label) {
  font-size: 15px;
}

:deep(.n-data-table-th),
:deep(.n-data-table-td) {
  border-right: 1px solid #e5e7eb;
  font-size: 14px;
}

:deep(.n-data-table th:last-child),
:deep(.n-data-table td:last-child) {
  border-right: none;
}

:deep(.n-data-table-th__title) {
  font-size: 14px;
  font-weight: 600;
}

:deep(.n-tag) {
  font-size: 13px;
}

:deep(.n-pagination) {
  font-size: 14px;
}

:deep(.n-base-select-option__content) {
  font-size: 14px;
}

/* Detail Modal */
.detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item strong {
  font-size: 13px;
  color: #666;
}

.content-section,
.images-section,
.ai-section,
.status-section,
.reply-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.review-content {
  background: #f9f9f9;
  padding: 12px;
  border-radius: 8px;
  white-space: pre-wrap;
  line-height: 1.6;
  margin: 0;
}

.images-grid {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.admin-reply {
  background: #f0f7ff;
  padding: 12px;
  border-radius: 8px;
  border-left: 3px solid #A88148;
  margin: 0;
  white-space: pre-wrap;
}

.timestamps {
  display: flex;
  justify-content: space-between;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
  color: #999;
  font-size: 12px;
}
</style>
