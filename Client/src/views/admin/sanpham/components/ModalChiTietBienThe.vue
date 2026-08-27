<script setup lang="ts">
import { reactive, ref } from 'vue'
import {
  NButton,
  NForm,
  NFormItem,
  NIcon,
  NImage,
  NInput,
  NInputNumber,
  NModal,
  NSelect,
  NSpace,
  NUpload,
  type UploadFileInfo,
} from 'naive-ui'
import { CloudUpload } from '@vicons/carbon'
import {
  getSanPhamChiTietDetail,
  updateSanPhamChiTiet,
  type SanPhamChiTietDetailResponse,
  type UpdateSanPhamChiTietRequest,
} from '@/service/api/admin/sanpham'
import { getAllMauSac } from '@/service/api/admin/mausac'
import { getAllKichCo } from '@/service/api/admin/kichco'
import { getAllThuongHieu } from '@/service/api/admin/thuonghieu'
import { getAllChatLieu } from '@/service/api/admin/chatlieu'
import { getAllCoAo } from '@/service/api/admin/coao'
import { getAllKieuDang } from '@/service/api/admin/kieudang'
import { getAllTayAo } from '@/service/api/admin/tayao'
import { getAllXuatXu } from '@/service/api/admin/xuatxu'
import { getAllKhoa } from '@/service/api/admin/khoa'
import { getAllHoaTiet } from '@/service/api/admin/hoatiet'
import request from '@/service/request'

const emit = defineEmits<{ (e: 'updated'): void }>()

type Option = { label: string; value: string }

const show = ref(false)
const detailForm = ref<SanPhamChiTietDetailResponse | null>(null)
const updateForm = reactive<UpdateSanPhamChiTietRequest>({})
const fileList = ref<UploadFileInfo[]>([])
const submitting = ref(false)

const mauSacOptions = ref<Option[]>([])
const kichCoOptions = ref<Option[]>([])
const thuongHieuOptions = ref<Option[]>([])
const chatLieuOptions = ref<Option[]>([])
const coAoOptions = ref<Option[]>([])
const kieuDangOptions = ref<Option[]>([])
const tayAoOptions = ref<Option[]>([])
const xuatXuOptions = ref<Option[]>([])
const khoaOptions = ref<Option[]>([])
const hoaTietOptions = ref<Option[]>([])

/** Chỉ tải danh sách thuộc tính một lần cho suốt vòng đời component. */
let dropdownPromise: Promise<void> | null = null

function toOptions(res: any, field: string): Option[] {
  return res?.items ? res.items.map((item: any) => ({ label: item[field], value: item.id })) : []
}

function loadDropdownData() {
  if (!dropdownPromise) {
    dropdownPromise = (async () => {
      const params = { page: 1, size: 1000, trangThai: 0 }
      const [mauSac, kichCo, thuongHieu, chatLieu, coAo, tayAo, xuatXu, khoa, kieuDang, hoaTiet] =
        await Promise.all([
          getAllMauSac(params),
          getAllKichCo(params),
          getAllThuongHieu(params),
          getAllChatLieu(params),
          getAllCoAo(params),
          getAllTayAo(params),
          getAllXuatXu(params),
          getAllKhoa(params),
          getAllKieuDang(params),
          getAllHoaTiet(params),
        ])
      mauSacOptions.value = toOptions(mauSac, 'tenMauSac')
      kichCoOptions.value = toOptions(kichCo, 'tenKichCo')
      thuongHieuOptions.value = toOptions(thuongHieu, 'tenThuongHieu')
      chatLieuOptions.value = toOptions(chatLieu, 'tenChatLieu')
      coAoOptions.value = toOptions(coAo, 'tenCoAo')
      tayAoOptions.value = toOptions(tayAo, 'tenTayAo')
      xuatXuOptions.value = toOptions(xuatXu, 'tenXuatXu')
      khoaOptions.value = toOptions(khoa, 'tenKhoa')
      kieuDangOptions.value = toOptions(kieuDang, 'tenKieuDang')
      hoaTietOptions.value = toOptions(hoaTiet, 'tenHoaTiet')
    })().catch((error) => {
      dropdownPromise = null
      throw error
    })
  }
  return dropdownPromise
}

/** Giữ giá trị hiện tại trong dropdown kể cả khi thuộc tính đó đã ngừng hoạt động. */
function ensureOptionExists(options: Option[], id?: string | null, name?: string | null) {
  if (!id || !name) return
  if (!options.find((opt) => opt.value === id)) {
    options.push({ label: name, value: id })
  }
}

function buildFileList(detail: SanPhamChiTietDetailResponse): UploadFileInfo[] {
  const imageUrls = detail.danhSachAnh?.length
    ? detail.danhSachAnh
    : detail.anhSanPham
      ? [detail.anhSanPham]
      : []

  return imageUrls.map((url, index) => ({
    id: `existing-image-${index}`,
    name: `Ảnh sản phẩm ${index + 1}`,
    status: 'finished',
    url,
  }))
}

async function resolveImageUrls(): Promise<string[]> {
  const imageUrls: string[] = []

  for (const item of fileList.value) {
    if (item.file) {
      const formData = new FormData()
      formData.append('file', item.file)

      const uploadRes = await request({
        url: '/api/v1/cloud/upload',
        method: 'POST',
        data: formData,
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      imageUrls.push(uploadRes.data.url)
    } else if (item.url) {
      imageUrls.push(item.url)
    }
  }

  return [...new Set(imageUrls)]
}

function formatMoneyInput(value: number | null) {
  if (value === null) return ''
  return value.toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.')
}

function parseMoneyInput(value: string) {
  return Number(value.replace(/\D/g, ''))
}

function confirmAction(title: string, content: string): Promise<boolean> {
  return new Promise((resolve) => {
    window.$dialog.warning({
      title,
      content,
      positiveText: 'Xác nhận',
      negativeText: 'Hủy',
      onPositiveClick: () => resolve(true),
      onNegativeClick: () => resolve(false),
      onClose: () => resolve(false),
    })
  })
}

/** Mở modal cho một biến thể; chỉ hiện lên khi đã tải xong dữ liệu. */
async function open(bienTheId: string) {
  try {
    const [detail] = await Promise.all([getSanPhamChiTietDetail(bienTheId), loadDropdownData()])

    detailForm.value = detail
    updateForm.thuongHieuId = detail.thuongHieuId
    updateForm.chatLieuId = detail.chatLieuId
    updateForm.khoaId = detail.khoaId
    updateForm.coAoId = detail.coAoId
    updateForm.kieuDangId = detail.kieuDangId
    updateForm.tayAoId = detail.tayAoId
    updateForm.xuatXuId = detail.xuatXuId
    updateForm.hoaTietId = detail.hoaTietId
    updateForm.mauSacId = detail.mauSacId
    updateForm.kichCoId = detail.kichCoId
    updateForm.giaBan = detail.giaBan
    updateForm.soLuong = detail.soLuong
    updateForm.moTa = detail.moTa
    updateForm.danhSachAnh = [...(detail.danhSachAnh || [])]
    updateForm.anhSanPham = undefined

    ensureOptionExists(mauSacOptions.value, detail.mauSacId, detail.tenMauSac)
    ensureOptionExists(kichCoOptions.value, detail.kichCoId, detail.tenKichCo)
    ensureOptionExists(thuongHieuOptions.value, detail.thuongHieuId, detail.tenThuongHieu)
    ensureOptionExists(chatLieuOptions.value, detail.chatLieuId, detail.tenChatLieu)
    ensureOptionExists(khoaOptions.value, detail.khoaId, detail.tenKhoa)
    ensureOptionExists(coAoOptions.value, detail.coAoId, detail.tenCoAo)
    ensureOptionExists(kieuDangOptions.value, detail.kieuDangId, detail.tenKieuDang)
    ensureOptionExists(tayAoOptions.value, detail.tayAoId, detail.tenTayAo)
    ensureOptionExists(xuatXuOptions.value, detail.xuatXuId, detail.tenXuatXu)
    ensureOptionExists(hoaTietOptions.value, detail.hoaTietId, detail.tenHoaTiet)

    fileList.value = buildFileList(detail)
    show.value = true
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải chi tiết biến thể')
  }
}

async function handleSubmit() {
  if (!detailForm.value || submitting.value) return

  if (updateForm.giaBan === null || updateForm.giaBan === undefined || updateForm.giaBan === 0) {
    window.$message.error('Giá bán không được để trống')
    return
  }
  if (!Number.isInteger(updateForm.giaBan)) {
    window.$message.error('Giá bán phải là số nguyên VNĐ')
    return
  }
  if (updateForm.giaBan < 0 || updateForm.giaBan > 1_000_000_000) {
    window.$message.error('Giá bán phải từ 1 đến 1.000.000.000 VNĐ')
    return
  }
  if (updateForm.soLuong === null || updateForm.soLuong === undefined) {
    window.$message.error('Số lượng không được để trống')
    return
  }
  if (!Number.isInteger(updateForm.soLuong)) {
    window.$message.error('Số lượng phải là số nguyên')
    return
  }
  if (updateForm.soLuong < 0 || updateForm.soLuong > 1_000_000) {
    window.$message.error('Số lượng phải từ 0 đến 1.000.000')
    return
  }

  if (fileList.value.length === 0) {
    window.$message.error('Vui lòng chọn ít nhất 1 ảnh cho biến thể')
    return
  }

  updateForm.moTa = updateForm.moTa?.trim().replace(/[ \t]+/g, ' ')
  const confirmed = await confirmAction(
    'Xác nhận cập nhật biến thể',
    `Lưu thay đổi cho biến thể ${detailForm.value.maSanPhamChiTiet}?`,
  )
  if (!confirmed) return

  submitting.value = true
  try {
    updateForm.danhSachAnh = await resolveImageUrls()
    updateForm.anhSanPham = undefined

    const res = await updateSanPhamChiTiet(detailForm.value.id, updateForm)
    window.$message.success(res.message || 'Cập nhật biến thể thành công')
    show.value = false
    emit('updated')
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể cập nhật biến thể')
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>

<template>
  <NModal
    v-model:show="show"
    preset="card"
    title="Cập nhật chi tiết sản phẩm"
    style="width: 1100px; max-height: 90vh"
  >
    <div style="max-height: calc(90vh - 180px); overflow-y: auto; padding-right: 8px">
      <NForm v-if="detailForm" label-placement="top" label-width="auto">
        <div class="detail-information-grid">
          <!-- CỘT 1: Thông tin cơ bản -->
          <div>
            <div class="detail-column-title">Thông tin cơ bản</div>
            <NFormItem label="Mã biến thể">
              <NInput :value="detailForm.maSanPhamChiTiet" disabled />
            </NFormItem>
            <NFormItem label="Tên sản phẩm">
              <NInput :value="detailForm.tenSanPham" disabled />
            </NFormItem>
            <NFormItem label="Màu sắc">
              <NSelect v-model:value="updateForm.mauSacId" :options="mauSacOptions" placeholder="Chọn màu sắc" />
            </NFormItem>
            <NFormItem label="Kích thước">
              <NSelect v-model:value="updateForm.kichCoId" :options="kichCoOptions" placeholder="Chọn kích thước" />
            </NFormItem>
            <NFormItem label="Giá bán" required>
              <NInputNumber
                v-model:value="updateForm.giaBan"
                :min="0"
                :max="1000000000"
                style="width: 100%"
                placeholder="0"
                :format="formatMoneyInput"
                :parse="parseMoneyInput"
              />
            </NFormItem>
            <NFormItem label="Số lượng tồn" required>
              <NInputNumber
                v-model:value="updateForm.soLuong"
                :min="0"
                :max="1000000"
                :precision="0"
                :format="formatMoneyInput"
                :parse="parseMoneyInput"
                style="width: 100%"
                placeholder="0"
              />
            </NFormItem>
          </div>

          <!-- CỘT 2: Thông tin chi tiết -->
          <div>
            <div class="detail-column-title">Thông tin chi tiết</div>
            <NFormItem label="Thương hiệu">
              <NSelect v-model:value="updateForm.thuongHieuId" :options="thuongHieuOptions" placeholder="Chọn thương hiệu" />
            </NFormItem>
            <NFormItem label="Chất liệu">
              <NSelect v-model:value="updateForm.chatLieuId" :options="chatLieuOptions" placeholder="Chọn chất liệu" />
            </NFormItem>
            <NFormItem label="Khoá">
              <NSelect v-model:value="updateForm.khoaId" :options="khoaOptions" placeholder="Chọn khoá" />
            </NFormItem>
            <NFormItem label="Cổ áo">
              <NSelect v-model:value="updateForm.coAoId" :options="coAoOptions" placeholder="Chọn cổ áo" />
            </NFormItem>
            <NFormItem label="Kiểu dáng">
              <NSelect v-model:value="updateForm.kieuDangId" :options="kieuDangOptions" placeholder="Chọn kiểu dáng" />
            </NFormItem>
            <NFormItem label="Tay áo">
              <NSelect v-model:value="updateForm.tayAoId" :options="tayAoOptions" placeholder="Chọn tay áo" />
            </NFormItem>
            <NFormItem label="Xuất xứ">
              <NSelect v-model:value="updateForm.xuatXuId" :options="xuatXuOptions" placeholder="Chọn xuất xứ" />
            </NFormItem>
            <NFormItem label="Hoạ tiết">
              <NSelect v-model:value="updateForm.hoaTietId" :options="hoaTietOptions" placeholder="Chọn hoạ tiết" />
            </NFormItem>
          </div>

          <!-- CỘT 3: Ảnh & Mã QR -->
          <div>
            <div class="detail-column-title">Ảnh & Mã QR</div>
            <NFormItem label="Ảnh biến thể" required>
              <NUpload
                v-model:file-list="fileList"
                list-type="image-card"
                :max="5"
                multiple
                :default-upload="false"
                accept="image/*"
                :image-group-props="{ showToolbar: true }"
                style="--n-item-size: 80px; width: 100%"
              >
                <div class="upload-trigger">
                  <NIcon size="16"><CloudUpload /></NIcon>
                  <span>Tải ảnh</span>
                </div>
              </NUpload>
            </NFormItem>
            <div v-if="detailForm.qrCode" class="qr-box">
              <div class="qr-box-title">MÃ QR BIẾN THỂ</div>
              <NImage
                :src="detailForm.qrCode"
                width="160"
                height="160"
                object-fit="contain"
                style="border-radius: 4px"
              />
            </div>
          </div>
        </div>

        <!-- Mô tả - full width ở dưới -->
        <div style="margin-top: 16px">
          <NFormItem label="Mô tả sản phẩm">
            <NInput
              v-model:value="updateForm.moTa"
              type="textarea"
              :rows="3"
              placeholder="Nhập mô tả sản phẩm..."
              maxlength="255"
              show-count
            />
          </NFormItem>
        </div>
      </NForm>
    </div>
    <template #footer>
      <NSpace justify="end">
        <NButton @click="show = false">Đóng</NButton>
        <NButton
          style="background-color: #a88148; border-color: #a88148; color: white"
          :loading="submitting"
          @click="handleSubmit"
        >
          Lưu thay đổi
        </NButton>
      </NSpace>
    </template>
  </NModal>
</template>

<style scoped>
.detail-information-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.detail-column-title {
  font-weight: 600;
  font-size: 14px;
  color: #1f2937;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid #e5e7eb;
}

.upload-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  font-size: 11px;
  color: #64748b;
}

.qr-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-top: 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 16px;
  background-color: #f8fafc;
}

.qr-box-title {
  font-size: 11px;
  color: #64748b;
  margin-bottom: 8px;
  font-weight: 600;
}
</style>
