<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
import type { DataTableColumns } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  NButton,
  NCard,
  NDataTable,
  NForm,
  NFormItemGi,
  NGrid,
  NInput,
  NModal,
  NPagination,
  NPopconfirm,
  NSelect,
  NSpace,
  NSwitch,
  NTag,
  NTimePicker,
  NTooltip,
} from 'naive-ui'
import { changeStatusCaLam, getAllCaLam, quickCreateDemoCaLam } from '@/service/api/admin/calam'
import type { CaLamResponse } from '@/service/api/admin/calam'
import { getAllNhanVien } from '@/service/api/admin/nhanvien'
import { useGiaoCaStore } from '@/store'
import { EditTwo } from '@icon-park/vue-next'
import ModalCauHinh from './components/TableModal.vue'

const giaoCaStore = useGiaoCaStore()
const isQuickCreating = ref(false)

const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)

const initialModel = {
  maOrTen: '',
  trangThai: null as number | null,
  tuGio: null as number | null,
  denGio: null as number | null,
}

const model = reactive({ ...initialModel })

const listData = ref<CaLamResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const errorMessage = ref('')

const showModal = ref(false)
const modalType = ref<'add' | 'edit'>('add')
const modalData = ref<CaLamResponse | null>(null)

const statusOptions = [
  { label: 'Hoạt động', value: 0 },
  { label: 'Ngưng hoạt động', value: 1 },
]

function formatTimeToString(timestamp: number | null): string {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}:00`
}

async function fetchCaLam(page = 1) {
  startLoading()
  errorMessage.value = ''
  try {
    const params: any = { page, size: pageSize.value }
    if (model.maOrTen) params.maOrTen = model.maOrTen
    if (model.trangThai !== null) params.trangThai = model.trangThai
    if (model.tuGio !== null) params.tuGio = formatTimeToString(model.tuGio)
    if (model.denGio !== null) params.denGio = formatTimeToString(model.denGio)

    const res = await getAllCaLam(params)
    if (res.items.length === 0 && page === 1)
      errorMessage.value = 'Không có ca làm phù hợp với tiêu chí lọc'

    listData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  }
  catch (error: any) {
    errorMessage.value = error.message || 'Không thể tải danh sách ca làm'
    window.$message?.error(errorMessage.value)
    listData.value = []
  }
  finally {
    endLoading()
  }
}

watch(model, () => { fetchCaLam(1) }, { deep: true })

function handleAdd() {
  modalType.value = 'add'
  modalData.value = null
  showModal.value = true
}

function handleEdit(row: CaLamResponse) {
  modalType.value = 'edit'
  modalData.value = row
  showModal.value = true
}

async function handleChangeStatus(id: string) {
  try {
    const res = await changeStatusCaLam(id)
    window.$message?.success(res?.message || 'Thay đổi trạng thái thành công!')
    fetchCaLam(currentPage.value)
  }
  catch (error: any) {
    window.$message?.error(error.message || 'Đã xảy ra lỗi khi thay đổi trạng thái!')
  }
}

function handleResetSearch() {
  Object.assign(model, { ...initialModel })
  fetchCaLam(1)
}

const showDemoModal = ref(false)
const selectedNhanVienIds = ref<string[]>([])
const nhanVienOptions = ref<{ label: string; value: string }[]>([])

async function loadNhanVienOptions() {
  try {
    const res = await getAllNhanVien({ page: 1, size: 200 })
    nhanVienOptions.value = (res.items || []).map(nv => ({
      label: `${nv.hoVaTen} (${nv.maNhanVien})`,
      value: nv.id,
    }))
  } catch (e) {
    console.error('Không tải được danh sách nhân viên', e)
  }
}

function handleQuickCreateDemo() {
  selectedNhanVienIds.value = []
  loadNhanVienOptions()
  showDemoModal.value = true
}

async function confirmQuickCreateDemo() {
  isQuickCreating.value = true
  try {
    const payload = selectedNhanVienIds.value.length > 0 ? { nhanVienIds: selectedNhanVienIds.value } : undefined
    const res = await quickCreateDemoCaLam(payload)
    window.$message?.success(res?.message || 'Đã tự động tạo ca làm phù hợp và phân ca cho nhân viên!')
    showDemoModal.value = false
    await fetchCaLam(1)
    await giaoCaStore.fetchShift()
  } catch (error: any) {
    window.$message?.error(error.message || 'Tạo ca làm demo thất bại')
  } finally {
    isQuickCreating.value = false
  }
}

function changePage(page: number) {
  fetchCaLam(page)
}

const columns: DataTableColumns<CaLamResponse> = [
  {
    title: 'STT', width: 80, align: 'center', titleAlign: 'center', key: 'orderNumber',
    render: row => row.orderNumber,
  },
  {
    title: 'Mã ca làm', width: 160, align: 'center', titleAlign: 'center', key: 'maCaLam',
    render: row => row.maCaLam || '-',
  },
  {
    title: 'Tên ca làm', align: 'center', titleAlign: 'center', key: 'tenCaLam',
    render: row =>
      row.maMau
        ? h(NTag, {
            color: { color: `${row.maMau}22`, textColor: row.maMau },
            bordered: false,
            style: 'padding: 4px 12px; border-radius: 6px; font-weight: 600;',
          }, { default: () => row.tenCaLam || '-' })
        : row.tenCaLam || '-',
  },
  {
    title: 'Thời gian', align: 'center', titleAlign: 'center', key: 'thoiGian',
    render: row => (row.thoiGianBatDau != null && row.thoiGianKetThuc != null
      ? `${row.thoiGianBatDau.substring(0, 5)} - ${row.thoiGianKetThuc.substring(0, 5)}`
      : '-'),
  },
  {
    title: 'Trạng thái', align: 'center', titleAlign: 'center', key: 'trangThai', width: 160,
    render: (row) => {
      const map: Record<string, { label: string, type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng hoạt động', type: 'error' },
      }
      const s = map[String(row.trangThai)] || { label: '-', type: 'info' as any }
      return h(NTag, { type: s.type, size: 'small', round: true }, { default: () => s.label })
    },
  },
  {
    title: 'Thao tác', align: 'center', titleAlign: 'center', width: 170, key: 'actions',
    render: (row: CaLamResponse) =>
      h(NSpace, { justify: 'center', align: 'center', size: 'small' }, [
        h(NTooltip, { trigger: 'hover', style: '--n-color: #A88148; background-color: #A88148; color: white;' }, {
          default: () => 'Sửa ca làm',
          trigger: () => h(NButton, {
            class: 'shift-guard-mutate', size: 'medium',
            style: 'background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;',
            onClick: (e: MouseEvent) => { e.stopPropagation(); handleEdit(row) },
          }, () => h(EditTwo, { theme: 'outline', size: 18, fill: '#A88148' })),
        }),
        h(NTooltip, { trigger: 'hover', style: '--n-color: #A88148; background-color: #A88148; color: white;' }, {
          default: () => 'Thay đổi trạng thái',
          trigger: () => h(NPopconfirm, {
            positiveText: 'Xác nhận', negativeText: 'Hủy',
            positiveButtonProps: { style: 'background-color:#A88148;color:#fff;border:none;' },
            negativeButtonProps: { style: 'border:1.5px solid #A88148;color:#A88148;background:#fff;' },
            onPositiveClick: async () => { await handleChangeStatus(row.id) },
          }, {
            default: () => 'Bạn có chắc muốn đổi trạng thái?',
            trigger: () => h(NSwitch, {
              class: 'shift-guard-mutate', size: 'medium',
              value: row.trangThai === 0,
              themeOverrides: { railColorActive: '#A88148' },
            }),
          }),
        }),
      ]),
  },
]

onMounted(() => { fetchCaLam() })
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <ModalCauHinh
      v-model:visible="showModal"
      :type="modalType"
      :modal-data="modalData"
      @refresh="fetchCaLam(currentPage)"
    />

    <NModal
      v-model:show="showDemoModal"
      preset="card"
      title="Tạo Ca Làm & Phân Ca Demo"
      style="width: 520px; border-radius: 12px;"
    >
      <div class="space-y-4">
        <div class="p-3 bg-amber-50 rounded-lg border border-amber-200">
          <div class="text-xs text-amber-700 font-semibold mb-1">THỜI GIAN BẮT ĐẦU CA</div>
          <div class="text-sm font-bold text-amber-900">Giờ hiện tại (Bắt đầu ngay lập tức để có thể Nhận Ca)</div>
        </div>
        <div>
          <label class="block text-xs font-semibold text-gray-600 mb-1.5">CHỌN NHÂN VIÊN VÀO CA</label>
          <NSelect
            v-model:value="selectedNhanVienIds"
            multiple
            clearable
            filterable
            :options="nhanVienOptions"
            placeholder="Chọn nhân viên (Để trống sẽ gán toàn bộ nhân viên)"
          />
          <p class="text-xs text-gray-400 mt-1">Để trống nếu muốn gán toàn bộ nhân viên vào ca này.</p>
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-2">
          <NButton @click="showDemoModal = false">Hủy</NButton>
          <NButton type="primary" color="#A88148" :loading="isQuickCreating" @click="confirmQuickCreateDemo">
            Tạo ca & Phân ca ngay
          </NButton>
        </div>
      </template>
    </NModal>

    <NSpace vertical size="large">
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý ca làm
        </h1>
      </div>

      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm :model="model" label-placement="top" :show-feedback="false">
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="8" label="Mã hoặc tên ca làm">
              <NInput v-model:value="model.maOrTen" placeholder="Nhập mã hoặc tên ca làm" clearable />
            </NFormItemGi>

            <NFormItemGi :span="5" label="Thời gian bắt đầu">
              <NTimePicker v-model:value="model.tuGio" format="HH:mm" placeholder="Thời gian bắt đầu" style="width: 100%" clearable />
            </NFormItemGi>

            <NFormItemGi :span="5" label="Thời gian kết thúc">
              <NTimePicker v-model:value="model.denGio" format="HH:mm" placeholder="Thời gian kết thúc" style="width: 100%" clearable />
            </NFormItemGi>

            <NFormItemGi :span="5" label="Trạng thái">
              <NSelect v-model:value="model.trangThai" :options="statusOptions" placeholder="Chọn trạng thái" clearable />
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                      @click="handleResetSearch"
                    >
                      <template #icon>
                        <icon-park-outline-refresh style="color: white;" />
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
        <div class="mb-6 flex items-start gap-3 flex-col">
          <div class="flex items-center gap-2 w-full">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
              <icon-park-outline-time />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">Danh sách ca làm</h2>
              <p class="text-xs text-gray-500 m-0">Quản lý thiết lập các ca làm việc</p>
            </div>

            <div class="ml-auto flex items-center gap-2">
              <NTooltip trigger="hover">
                <template #trigger>
                  <NButton
                    type="primary"
                    secondary
                    style="border-radius: 6px; font-weight: 600; padding: 0 16px; font-size: 14px; height: 34px;"
                    :loading="isQuickCreating"
                    @click="handleQuickCreateDemo"
                  >
                    <template #icon>
                      <icon-park-outline-plus style="font-size: 16px;" />
                    </template>
                    Tạo ca & Phân ca demo
                  </NButton>
                </template>
                <span>Tự động tạo ca phù hợp với giờ hiện tại và gán nhân viên vào ca ngay</span>
              </NTooltip>

              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <NButton
                    class="shift-guard-mutate"
                    color="#A88148"
                    style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                    @click="handleAdd"
                  >
                    <template #icon>
                      <icon-park-outline-plus style="color: white; font-size: 18px;" />
                    </template>
                  </NButton>
                </template>
                <span>Thêm mới ca làm</span>
              </NTooltip>
            </div>
          </div>
        </div>

        <NSpace vertical size="large">
          <NDataTable :columns="columns" :data="listData" :loading="loading" bordered striped size="small" />

          <div class="flex items-center justify-between w-full">
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} ca làm</span>

            <NPagination
              :page="currentPage"
              :page-count="Math.ceil(totalItems / pageSize)"
              :page-size="pageSize"
              :page-slot="7"
              :show-size-picker="false"
              @update:page="changePage"
            />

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
              @update:value="(size: number) => { pageSize = size; fetchCaLam(1) }"
            />
          </div>
        </NSpace>
      </NCard>
    </NSpace>
  </div>
</template>

<style scoped>
:deep(.n-card-header__main) { font-size: 16px; font-weight: 600; }
:deep(.n-form-item-label) { font-size: 15px; }
:deep(.n-data-table-th), :deep(.n-data-table-td) { border-right: 1px solid #e5e7eb; font-size: 14px; }
:deep(.n-data-table th:last-child), :deep(.n-data-table td:last-child) { border-right: none; }
:deep(.n-data-table-th__title) { font-size: 14px; font-weight: 600; }
:deep(.n-tag) { font-size: 13px; }
:deep(.n-pagination) { font-size: 14px; }
:deep(.n-base-select-option__content) { font-size: 14px; }
</style>