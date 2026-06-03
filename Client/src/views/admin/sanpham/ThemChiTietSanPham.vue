<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { FormInst, FormRules } from 'naive-ui'
import {
  NButton,
  NCard,
  NCheckbox,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NInputNumber,
  NModal,
  NSelect,
  NSpace,
  NTag,
} from 'naive-ui'
import { Add, TrashCan } from '@vicons/carbon'
import { addSanPham, type AddSanPhamRequest, type ChiTietSanPhamRequest } from '@/service/api/admin/sanpham'
import { getAllChatLieu, addChatLieu } from '@/service/api/admin/chatlieu'
import { getAllThuongHieu, addThuongHieu } from '@/service/api/admin/thuonghieu'
import { getAllXuatXu, addXuatXu } from '@/service/api/admin/xuatxu'
import { getAllCoAo, addCoAo } from '@/service/api/admin/coao'
import { getAllTayAo, addTayAo } from '@/service/api/admin/tayao'
import { getAllKhoa, addKhoa } from '@/service/api/admin/khoa'
import { getAllHoaTiet, addHoaTiet } from '@/service/api/admin/hoatiet'
import { getAllMauSac, type MauSacResponse } from '@/service/api/admin/mausac'
import { getAllKichCo, type KichCoResponse } from '@/service/api/admin/kichco'

const router = useRouter()
const formRef = ref<FormInst | null>(null)
const loading = ref(false)

const form = reactive({
  tenSanPham: '',
  moTa: '',
  thuongHieuId: null as string | null,
  xuatXuId: null as string | null,
  chatLieuId: null as string | null,
  coAoId: null as string | null,
  tayAoId: null as string | null,
  khoaId: null as string | null,
  hoaTietId: null as string | null,
})

const thuongHieuOptions = ref<Array<{ label: string; value: string }>>([])
const xuatXuOptions = ref<Array<{ label: string; value: string }>>([])
const chatLieuOptions = ref<Array<{ label: string; value: string }>>([])
const coAoOptions = ref<Array<{ label: string; value: string }>>([])
const tayAoOptions = ref<Array<{ label: string; value: string }>>([])
const khoaOptions = ref<Array<{ label: string; value: string }>>([])
const hoaTietOptions = ref<Array<{ label: string; value: string }>>([])
const mauSacList = ref<MauSacResponse[]>([])
const kichCoList = ref<KichCoResponse[]>([])

const thuongHieuSearch = ref('')
const chatLieuSearch = ref('')
const xuatXuSearch = ref('')
const coAoSearch = ref('')
const tayAoSearch = ref('')
const khoaSearch = ref('')
const hoaTietSearch = ref('')

const thuongHieuOptionsWithAdd = computed(() => {
  if (!thuongHieuSearch.value) return thuongHieuOptions.value
  const filtered = thuongHieuOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(thuongHieuSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === thuongHieuSearch.value.toLowerCase())
  if (!hasExact && thuongHieuSearch.value.trim()) {
    return [{ label: `Thêm mới "${thuongHieuSearch.value}"`, value: `__CREATE__${thuongHieuSearch.value}` }, ...filtered]
  }
  return filtered
})

const chatLieuOptionsWithAdd = computed(() => {
  if (!chatLieuSearch.value) return chatLieuOptions.value
  const filtered = chatLieuOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(chatLieuSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === chatLieuSearch.value.toLowerCase())
  if (!hasExact && chatLieuSearch.value.trim()) {
    return [{ label: `Thêm mới "${chatLieuSearch.value}"`, value: `__CREATE__${chatLieuSearch.value}` }, ...filtered]
  }
  return filtered
})

const xuatXuOptionsWithAdd = computed(() => {
  if (!xuatXuSearch.value) return xuatXuOptions.value
  const filtered = xuatXuOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(xuatXuSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === xuatXuSearch.value.toLowerCase())
  if (!hasExact && xuatXuSearch.value.trim()) {
    return [{ label: `Thêm mới "${xuatXuSearch.value}"`, value: `__CREATE__${xuatXuSearch.value}` }, ...filtered]
  }
  return filtered
})

const coAoOptionsWithAdd = computed(() => {
  if (!coAoSearch.value) return coAoOptions.value
  const filtered = coAoOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(coAoSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === coAoSearch.value.toLowerCase())
  if (!hasExact && coAoSearch.value.trim()) {
    return [{ label: `Thêm mới "${coAoSearch.value}"`, value: `__CREATE__${coAoSearch.value}` }, ...filtered]
  }
  return filtered
})

const tayAoOptionsWithAdd = computed(() => {
  if (!tayAoSearch.value) return tayAoOptions.value
  const filtered = tayAoOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(tayAoSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === tayAoSearch.value.toLowerCase())
  if (!hasExact && tayAoSearch.value.trim()) {
    return [{ label: `Thêm mới "${tayAoSearch.value}"`, value: `__CREATE__${tayAoSearch.value}` }, ...filtered]
  }
  return filtered
})

const khoaOptionsWithAdd = computed(() => {
  if (!khoaSearch.value) return khoaOptions.value
  const filtered = khoaOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(khoaSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === khoaSearch.value.toLowerCase())
  if (!hasExact && khoaSearch.value.trim()) {
    return [{ label: `Thêm mới "${khoaSearch.value}"`, value: `__CREATE__${khoaSearch.value}` }, ...filtered]
  }
  return filtered
})

const hoaTietOptionsWithAdd = computed(() => {
  if (!hoaTietSearch.value) return hoaTietOptions.value
  const filtered = hoaTietOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(hoaTietSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === hoaTietSearch.value.toLowerCase())
  if (!hasExact && hoaTietSearch.value.trim()) {
    return [{ label: `Thêm mới "${hoaTietSearch.value}"`, value: `__CREATE__${hoaTietSearch.value}` }, ...filtered]
  }
  return filtered
})

const selectedMauSac = ref<string[]>([])
const selectedKichCo = ref<string[]>([])
const showMauSacModal = ref(false)
const showKichCoModal = ref(false)
const showBulkEditModal = ref(false)
const bulkEditColor = ref<string | null>(null)
const bulkEditData = reactive({
  soLuong: 0,
  giaNhap: 0,
  giaBan: 0,
})

interface VariantItem {
  mauSacId: string
  mauSacTen: string
  kichCoId: string
  kichCoTen: string
  soLuong: number
  giaNhap: number
  giaBan: number
  anhSanPham: string
  selected?: boolean
}

const variants = ref<VariantItem[]>([])
const filterColor = ref<string | null>(null)
const selectedVariantsByColor = ref<Record<string, boolean>>({})

const rules: FormRules = {
  tenSanPham: [
    { required: true, message: 'Vui lòng nhập tên sản phẩm', trigger: ['blur', 'input'] },
    { min: 2, max: 200, message: 'Tên sản phẩm phải từ 2 đến 200 ký tự', trigger: ['blur', 'input'] },
  ],
}

function isAllSelectedInColor(colorId: string): boolean {
  const colorVariants = variants.value.filter((v) => v.mauSacId === colorId)
  return colorVariants.length > 0 && colorVariants.every((v) => v.selected)
}

function toggleAllInColor(colorId: string) {
  const allSelected = isAllSelectedInColor(colorId)
  variants.value.forEach((v) => {
    if (v.mauSacId === colorId) {
      v.selected = !allSelected
    }
  })
}

function getSelectedCountInColor(colorId: string): number {
  return variants.value.filter((v) => v.mauSacId === colorId && v.selected).length
}

async function loadDropdownData() {
  try {
    const [chatLieuRes, thuongHieuRes, xuatXuRes, coAoRes, tayAoRes, khoaRes, hoaTietRes, mauSacRes, kichCoRes] =
      await Promise.all([
        getAllChatLieu({ page: 1, size: 1000, trangThai: 0 }),
        getAllThuongHieu({ page: 1, size: 1000, trangThai: 0 }),
        getAllXuatXu({ page: 1, size: 1000, trangThai: 0 }),
        getAllCoAo({ page: 1, size: 1000, trangThai: 0 }),
        getAllTayAo({ page: 1, size: 1000, trangThai: 0 }),
        getAllKhoa({ page: 1, size: 1000, trangThai: 0 }),
        getAllHoaTiet({ page: 1, size: 1000, trangThai: 0 }),
        getAllMauSac({ page: 1, size: 1000, trangThai: 0 }),
        getAllKichCo({ page: 1, size: 1000, trangThai: 0 }),
      ])
    chatLieuOptions.value = chatLieuRes.items.map((item: any) => ({ label: item.tenChatLieu, value: item.id }))
    thuongHieuOptions.value = thuongHieuRes.items.map((item: any) => ({ label: item.tenThuongHieu, value: item.id }))
    xuatXuOptions.value = xuatXuRes.items.map((item: any) => ({ label: item.tenXuatXu, value: item.id }))
    coAoOptions.value = coAoRes.items.map((item: any) => ({ label: item.tenCoAo, value: item.id }))
    tayAoOptions.value = tayAoRes.items.map((item: any) => ({ label: item.tenTayAo, value: item.id }))
    khoaOptions.value = khoaRes.items.map((item: any) => ({ label: item.tenKhoa, value: item.id }))
    hoaTietOptions.value = hoaTietRes.items.map((item: any) => ({ label: item.tenHoaTiet, value: item.id }))
    mauSacList.value = mauSacRes.items
    kichCoList.value = kichCoRes.items
  } catch (error: any) {
    window.$message.error('Không thể tải dữ liệu')
  }
}

function openMauSacModal() {
  showMauSacModal.value = true
}

function openKichCoModal() {
  showKichCoModal.value = true
}

function confirmMauSac() {
  showMauSacModal.value = false
  generateVariants()
}

function confirmKichCo() {
  showKichCoModal.value = false
  generateVariants()
}

function generateVariants() {
  const newVariants: VariantItem[] = []
  for (const mauSacId of selectedMauSac.value) {
    const mauSac = mauSacList.value.find((m) => m.id === mauSacId)
    for (const kichCoId of selectedKichCo.value) {
      const kichCo = kichCoList.value.find((k) => k.id === kichCoId)
      const existing = variants.value.find((v) => v.mauSacId === mauSacId && v.kichCoId === kichCoId)
      newVariants.push({
        mauSacId,
        mauSacTen: mauSac?.tenMauSac || '',
        kichCoId,
        kichCoTen: kichCo?.tenKichCo || '',
        soLuong: existing?.soLuong || 0,
        giaNhap: existing?.giaNhap || 0,
        giaBan: existing?.giaBan || 0,
        anhSanPham: existing?.anhSanPham || '',
        selected: existing?.selected || false,
      })
    }
  }
  variants.value = newVariants
}

const filteredVariants = computed(() => {
  if (!filterColor.value) return variants.value
  return variants.value.filter((v) => v.mauSacId === filterColor.value)
})

const groupedVariants = computed(() => {
  const groups: Record<string, VariantItem[]> = {}
  filteredVariants.value.forEach((v) => {
    if (!groups[v.mauSacTen]) {
      groups[v.mauSacTen] = []
    }
    groups[v.mauSacTen].push(v)
  })
  return groups
})

function openBulkEdit(colorId: string) {
  const colorVariants = variants.value.filter((v) => v.mauSacId === colorId && v.selected)
  if (colorVariants.length === 0) {
    window.$message.warning('Vui lòng chọn ít nhất một biến thể để sửa nhanh')
    return
  }
  bulkEditColor.value = colorId
  bulkEditData.soLuong = 0
  bulkEditData.giaNhap = 0
  bulkEditData.giaBan = 0
  showBulkEditModal.value = true
}

function applyBulkEdit() {
  if (!bulkEditColor.value) return
  let count = 0
  variants.value.forEach((v) => {
    if (v.mauSacId === bulkEditColor.value && v.selected) {
      v.soLuong = bulkEditData.soLuong
      v.giaNhap = bulkEditData.giaNhap
      v.giaBan = bulkEditData.giaBan
      count++
    }
  })
  showBulkEditModal.value = false
  window.$message.success(`Cập nhật nhanh ${count} biến thể thành công`)
}

function handleImageUpload(variant: VariantItem, event: Event) {
  const input = event.target as HTMLInputElement
  if (input.files && input.files[0]) {
    const file = input.files[0]
    const reader = new FileReader()
    reader.onload = (e) => {
      variant.anhSanPham = e.target?.result as string
    }
    reader.readAsDataURL(file)
  }
}

function triggerImageUpload(variant: VariantItem) {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.onchange = (e) => handleImageUpload(variant, e)
  input.click()
}

function removeVariant(index: number) {
  variants.value.splice(index, 1)
}

async function handleThuongHieuChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '')
    try {
      await addThuongHieu({ tenThuongHieu: name })
      window.$message.success('Thêm thương hiệu thành công')
      await loadDropdownData()
      const newItem = thuongHieuOptions.value.find((item) => item.label === name)
      if (newItem) {
        form.thuongHieuId = newItem.value
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm thương hiệu')
      form.thuongHieuId = null
    }
  }
}

async function handleChatLieuChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '')
    try {
      await addChatLieu({ tenChatLieu: name })
      window.$message.success('Thêm chất liệu thành công')
      await loadDropdownData()
      const newItem = chatLieuOptions.value.find((item) => item.label === name)
      if (newItem) {
        form.chatLieuId = newItem.value
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm chất liệu')
      form.chatLieuId = null
    }
  }
}

async function handleXuatXuChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '')
    try {
      await addXuatXu({ tenXuatXu: name })
      window.$message.success('Thêm xuất xứ thành công')
      await loadDropdownData()
      const newItem = xuatXuOptions.value.find((item) => item.label === name)
      if (newItem) {
        form.xuatXuId = newItem.value
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm xuất xứ')
      form.xuatXuId = null
    }
  }
}

async function handleCoAoChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '')
    try {
      await addCoAo({ tenCoAo: name })
      window.$message.success('Thêm cổ áo thành công')
      await loadDropdownData()
      const newItem = coAoOptions.value.find((item) => item.label === name)
      if (newItem) {
        form.coAoId = newItem.value
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm cổ áo')
      form.coAoId = null
    }
  }
}

async function handleTayAoChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '')
    try {
      await addTayAo({ tenTayAo: name })
      window.$message.success('Thêm tay áo thành công')
      await loadDropdownData()
      const newItem = tayAoOptions.value.find((item) => item.label === name)
      if (newItem) {
        form.tayAoId = newItem.value
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm tay áo')
      form.tayAoId = null
    }
  }
}

async function handleKhoaChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '')
    try {
      await addKhoa({ tenKhoa: name })
      window.$message.success('Thêm khoá thành công')
      await loadDropdownData()
      const newItem = khoaOptions.value.find((item) => item.label === name)
      if (newItem) {
        form.khoaId = newItem.value
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm khoá')
      form.khoaId = null
    }
  }
}

async function handleHoaTietChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '')
    try {
      await addHoaTiet({ tenHoaTiet: name })
      window.$message.success('Thêm hoạ tiết thành công')
      await loadDropdownData()
      const newItem = hoaTietOptions.value.find((item) => item.label === name)
      if (newItem) {
        form.hoaTietId = newItem.value
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm hoạ tiết')
      form.hoaTietId = null
    }
  }
}

async function handleSubmit() {
  await formRef.value?.validate()
  if (variants.value.length === 0) {
    window.$message.error('Vui lòng thêm ít nhất một biến thể sản phẩm')
    return
  }
  loading.value = true
  try {
    const chiTietList: ChiTietSanPhamRequest[] = variants.value.map((v) => ({
      mauSacId: v.mauSacId,
      kichCoId: v.kichCoId,
      soLuong: v.soLuong,
      giaNhap: v.giaNhap,
      giaBan: v.giaBan,
      anhSanPham: v.anhSanPham,
    }))
    const request: AddSanPhamRequest = {
      tenSanPham: form.tenSanPham.trim(),
      moTa: form.moTa,
      thuongHieuId: form.thuongHieuId || undefined,
      xuatXuId: form.xuatXuId || undefined,
      chatLieuId: form.chatLieuId || undefined,
      coAoId: form.coAoId || undefined,
      tayAoId: form.tayAoId || undefined,
      khoaId: form.khoaId || undefined,
      hoaTietId: form.hoaTietId || undefined,
      chiTietList,
    }
    const res = await addSanPham(request)
    window.$message.success(res.message || 'Tạo sản phẩm thành công')
    router.push('/san-pham/danh-sach')
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tạo sản phẩm')
  } finally {
    loading.value = false
  }
}

function handleCancel() {
  router.push('/san-pham/danh-sach')
}

onMounted(() => {
  loadDropdownData()
})
</script>

<template>
  <div class="them-san-pham-page">
    <div class="page-header">
      <h1>Quản lý sản phẩm / Danh sách sản phẩm</h1>
    </div>

    <NCard class="form-card" :bordered="false" title="THÔNG TIN CHUNG">
      <NForm ref="formRef" :model="form" :rules="rules" label-placement="top">
        <NFormItem label="Tên sản phẩm" path="tenSanPham">
          <NInput v-model:value="form.tenSanPham" placeholder="Nhập tên sản phẩm" />
        </NFormItem>
        <div class="form-grid">
          <NFormItem label="Thương hiệu">
            <NSelect
              v-model:value="form.thuongHieuId"
              :options="thuongHieuOptionsWithAdd"
              filterable
              clearable
              placeholder="Tìm hoặc chọn thương hiệu..."
              @search="(value) => (thuongHieuSearch = value)"
              @update:value="handleThuongHieuChange"
            />
          </NFormItem>
          <NFormItem label="Chất liệu">
            <NSelect
              v-model:value="form.chatLieuId"
              :options="chatLieuOptionsWithAdd"
              filterable
              clearable
              placeholder="Tìm hoặc chọn chất liệu..."
              @search="(value) => (chatLieuSearch = value)"
              @update:value="handleChatLieuChange"
            />
          </NFormItem>
        </div>
        <div class="form-grid">
          <NFormItem label="Cổ áo">
            <NSelect
              v-model:value="form.coAoId"
              :options="coAoOptionsWithAdd"
              filterable
              clearable
              placeholder="Tìm hoặc chọn cổ áo..."
              @search="(value) => (coAoSearch = value)"
              @update:value="handleCoAoChange"
            />
          </NFormItem>
          <NFormItem label="Tay áo">
            <NSelect
              v-model:value="form.tayAoId"
              :options="tayAoOptionsWithAdd"
              filterable
              clearable
              placeholder="Tìm hoặc chọn tay áo..."
              @search="(value) => (tayAoSearch = value)"
              @update:value="handleTayAoChange"
            />
          </NFormItem>
        </div>
        <div class="form-grid">
          <NFormItem label="Xuất xứ">
            <NSelect
              v-model:value="form.xuatXuId"
              :options="xuatXuOptionsWithAdd"
              filterable
              clearable
              placeholder="Tìm hoặc chọn xuất xứ..."
              @search="(value) => (xuatXuSearch = value)"
              @update:value="handleXuatXuChange"
            />
          </NFormItem>
          <NFormItem label="Khoá">
            <NSelect
              v-model:value="form.khoaId"
              :options="khoaOptionsWithAdd"
              filterable
              clearable
              placeholder="Tìm hoặc chọn khoá..."
              @search="(value) => (khoaSearch = value)"
              @update:value="handleKhoaChange"
            />
          </NFormItem>
        </div>
        <NFormItem label="Hoạ tiết">
          <NSelect
            v-model:value="form.hoaTietId"
            :options="hoaTietOptionsWithAdd"
            filterable
            clearable
            placeholder="Tìm hoặc chọn hoạ tiết..."
            @search="(value) => (hoaTietSearch = value)"
            @update:value="handleHoaTietChange"
          />
        </NFormItem>
        <NFormItem label="Mô tả sản phẩm">
          <NInput
            v-model:value="form.moTa"
            type="textarea"
            :rows="4"
            placeholder="Nhập mô tả chi tiết..."
          />
        </NFormItem>
      </NForm>
    </NCard>

    <NCard class="variant-card" :bordered="false" title="MÀU SẮC & KÍCH CỠ">
      <div class="variant-selector">
        <div class="selector-row">
          <div class="selector-label">Màu sắc:</div>
          <div class="selector-tags">
            <NTag
              v-for="id in selectedMauSac"
              :key="id"
              closable
              @close="selectedMauSac = selectedMauSac.filter((i) => i !== id)"
            >
              {{ mauSacList.find((m) => m.id === id)?.tenMauSac }}
            </NTag>
            <NButton size="small" @click="openMauSacModal">
              <template #icon>
                <NIcon><Add /></NIcon>
              </template>
            </NButton>
          </div>
        </div>
        <div class="selector-row">
          <div class="selector-label">Kích cỡ:</div>
          <div class="selector-tags">
            <NTag
              v-for="id in selectedKichCo"
              :key="id"
              closable
              @close="selectedKichCo = selectedKichCo.filter((i) => i !== id)"
            >
              {{ kichCoList.find((k) => k.id === id)?.tenKichCo }}
            </NTag>
            <NButton size="small" @click="openKichCoModal">
              <template #icon>
                <NIcon><Add /></NIcon>
              </template>
            </NButton>
          </div>
        </div>
      </div>
    </NCard>

    <div v-if="variants.length > 0" class="variants-section">
      <div class="filter-bar">
        <NSelect
          v-model:value="filterColor"
          :options="[
            { label: 'Tất cả màu', value: null },
            ...selectedMauSac.map((id) => ({
              label: mauSacList.find((m) => m.id === id)?.tenMauSac || '',
              value: id,
            })),
          ]"
          placeholder="Lọc theo màu"
          style="width: 200px"
        />
      </div>

      <div v-for="(items, colorName) in groupedVariants" :key="colorName" class="color-group">
        <NCard :bordered="false" class="color-group-card">
          <template #header>
            <div class="color-group-header">
              <span class="color-group-title">Danh sách sản phẩm màu {{ colorName }}</span>
              <NSpace>
                <NButton size="small" @click="openBulkEdit(items[0].mauSacId)">Khởi phục</NButton>
                <NButton size="small" type="error" @click="openBulkEdit(items[0].mauSacId)">
                  Sửa nhanh ({{ getSelectedCountInColor(items[0].mauSacId) }})
                </NButton>
              </NSpace>
            </div>
          </template>
          <div class="variant-table">
            <div class="variant-table-header">
              <div class="col-checkbox">
                <NCheckbox :checked="isAllSelectedInColor(items[0].mauSacId)" @update:checked="() => toggleAllInColor(items[0].mauSacId)" />
              </div>
              <div class="col-size">Kích cỡ</div>
              <div class="col-qty">Số lượng</div>
              <div class="col-price">Giá nhập (VNĐ)</div>
              <div class="col-price">Giá bán (VNĐ)</div>
              <div class="col-image">Xóa</div>
              <div class="col-image">ẢNH SẢN PHẨM</div>
              <div class="col-actions">0 ảnh</div>
            </div>
            <div v-for="(item, index) in items" :key="index" class="variant-table-row">
              <div class="col-checkbox">
                <NCheckbox v-model:checked="item.selected" />
              </div>
              <div class="col-size">{{ item.kichCoTen }}</div>
              <div class="col-qty">
                <NInputNumber v-model:value="item.soLuong" :min="0" size="small" style="width: 100%" />
              </div>
              <div class="col-price">
                <NInputNumber v-model:value="item.giaNhap" :min="0" size="small" style="width: 100%" />
              </div>
              <div class="col-price">
                <NInputNumber v-model:value="item.giaBan" :min="0" size="small" style="width: 100%" />
              </div>
              <div class="col-image">
                <NButton size="small" quaternary circle @click="removeVariant(variants.indexOf(item))">
                  <template #icon>
                    <NIcon color="#ef4444"><TrashCan /></NIcon>
                  </template>
                </NButton>
              </div>
              <div class="col-image">
                <div v-if="item.anhSanPham" class="image-preview" @click="triggerImageUpload(item)">
                  <img :src="item.anhSanPham" alt="Preview" />
                </div>
                <div v-else class="image-placeholder" @click="triggerImageUpload(item)">Chọn ảnh</div>
              </div>
              <div class="col-actions">{{ item.anhSanPham ? '1 ảnh' : '0 ảnh' }}</div>
            </div>
          </div>
        </NCard>
      </div>
    </div>

    <div class="form-actions">
      <NSpace justify="end">
        <NButton @click="handleCancel">Huỷ bỏ</NButton>
        <NButton class="gold-button" :loading="loading" @click="handleSubmit">Hoàn tất</NButton>
      </NSpace>
    </div>

    <NModal v-model:show="showMauSacModal" preset="card" title="Chọn Màu sắc" style="width: 600px">
      <div class="color-grid">
        <div
          v-for="mauSac in mauSacList"
          :key="mauSac.id"
          class="color-item"
          :class="{ selected: selectedMauSac.includes(mauSac.id) }"
          @click="
            selectedMauSac.includes(mauSac.id)
              ? (selectedMauSac = selectedMauSac.filter((i) => i !== mauSac.id))
              : selectedMauSac.push(mauSac.id)
          "
        >
          {{ mauSac.tenMauSac }}
        </div>
      </div>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showMauSacModal = false">Đóng</NButton>
          <NButton class="gold-button" @click="confirmMauSac">Xác nhận</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal v-model:show="showKichCoModal" preset="card" title="Chọn Kích cỡ" style="width: 600px">
      <div class="size-grid">
        <div
          v-for="kichCo in kichCoList"
          :key="kichCo.id"
          class="size-item"
          :class="{ selected: selectedKichCo.includes(kichCo.id) }"
          @click="
            selectedKichCo.includes(kichCo.id)
              ? (selectedKichCo = selectedKichCo.filter((i) => i !== kichCo.id))
              : selectedKichCo.push(kichCo.id)
          "
        >
          {{ kichCo.tenKichCo }}
        </div>
      </div>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showKichCoModal = false">Đóng</NButton>
          <NButton class="gold-button" @click="confirmKichCo">Xác nhận</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal v-model:show="showBulkEditModal" preset="card" :title="`Cập nhật nhanh: Màu ${bulkEditColor ? mauSacList.find(m => m.id === bulkEditColor)?.tenMauSac : ''}`" style="width: 400px">
      <div class="bulk-edit-form">
        <div class="bulk-edit-note">Đang áp dụng cho {{ bulkEditColor ? getSelectedCountInColor(bulkEditColor) : 0 }} phân loại.</div>
        <NFormItem label="Số lượng">
          <NInputNumber v-model:value="bulkEditData.soLuong" :min="0" style="width: 100%" />
        </NFormItem>
        <NFormItem label="Giá nhập">
          <NInputNumber v-model:value="bulkEditData.giaNhap" :min="0" style="width: 100%" />
        </NFormItem>
        <NFormItem label="Giá bán">
          <NInputNumber v-model:value="bulkEditData.giaBan" :min="0" style="width: 100%" />
        </NFormItem>
      </div>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showBulkEditModal = false">Đóng</NButton>
          <NButton class="gold-button" @click="applyBulkEdit">Áp dụng</NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>

<style scoped>
.them-san-pham-page {
  min-height: 100%;
  padding: 24px;
  background: #f4f6f9;
}

.page-header {
  margin-bottom: 18px;
}

.page-header h1 {
  margin: 0;
  color: #111827;
  font-size: 22px;
  font-weight: 800;
}

.form-card,
.variant-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.variant-selector {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.selector-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.selector-label {
  min-width: 80px;
  font-weight: 600;
  color: #111827;
}

.selector-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex: 1;
}

.filter-bar {
  margin-bottom: 16px;
}

.variants-section {
  margin-bottom: 16px;
}

.color-group {
  margin-bottom: 16px;
}

.color-group-card {
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.color-group-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.color-group-title {
  font-weight: 700;
  color: #111827;
}

.variant-table {
  display: flex;
  flex-direction: column;
}

.variant-table-header,
.variant-table-row {
  display: grid;
  grid-template-columns: 50px 100px 120px 150px 150px 60px 150px 80px;
  gap: 12px;
  align-items: center;
  padding: 12px 0;
}

.variant-table-header {
  font-weight: 600;
  color: #475569;
  border-bottom: 1px solid #e5e7eb;
}

.variant-table-row {
  border-bottom: 1px solid #f1f5f9;
}

.col-checkbox {
  text-align: center;
}

.col-size {
  font-weight: 600;
}

.col-qty,
.col-price {
  display: flex;
  align-items: center;
}

.col-image {
  display: flex;
  justify-content: center;
}

.col-actions {
  text-align: center;
  color: #64748b;
  font-size: 13px;
}

.image-placeholder {
  width: 100px;
  height: 60px;
  border: 2px dashed #d1d5db;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  font-size: 12px;
  cursor: pointer;
}

.image-placeholder:hover {
  border-color: #a98248;
  color: #a98248;
}

.image-preview {
  width: 100px;
  height: 60px;
  border: 2px solid #e5e7eb;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
}

.image-preview:hover {
  border-color: #a98248;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.form-actions {
  margin-top: 24px;
}

.color-grid,
.size-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
}

.color-item,
.size-item {
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  font-weight: 500;
}

.color-item:hover,
.size-item:hover {
  border-color: #a98248;
  background: #fff7ed;
}

.color-item.selected,
.size-item.selected {
  border-color: #a98248;
  background: #a98248;
  color: #fff;
}

.bulk-edit-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.bulk-edit-note {
  padding: 12px;
  background: #f0f9ff;
  border-radius: 6px;
  color: #0369a1;
  font-size: 13px;
}

.gold-button {
  background-color: #a98248;
  border-color: #a98248;
  color: #fff;
  font-weight: 600;
}

.gold-button:hover,
.gold-button:focus {
  background-color: #b89158;
  border-color: #b89158;
  color: #fff;
}

.gold-button:active {
  background-color: #92723f;
  border-color: #92723f;
  color: #fff;
}

@media (max-width: 1200px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .variant-table-header,
  .variant-table-row {
    grid-template-columns: 40px 80px 100px 120px 120px 50px 120px 70px;
    gap: 8px;
  }
}
</style>
