<script setup lang="ts">
import { ref, onMounted, computed, watch, h, resolveComponent, onUnmounted } from 'vue'
import { useMessage, useDialog, NButton, NIcon, NSelect, NPagination, NInputNumber, NDataTable, NImage, NText, NTooltip, NScrollbar, NModal } from 'naive-ui'
import {
  getAllHoaDonCho, taoHoaDonCho, xoaHoaDonCho,
  getSanPhamGioHang, themSanPhamGioHang,
  tangGiamSoLuongSanPhamGioHang, xoaSanPhamGioHang,
  defaultKhachHangLai, chonKhachHang, getGoiYPgg, getAllPTTT, thanhToan, checkPgg, checkDgg, checkThongTin, updateLoaiHoaDon
} from '@/service/api/admin/banhang'
import type { DanhSachHoaDonChoResponse, DanhSachSanPhamGioHangResponse, PhieuGiamGiaBanHangResponse, PhuongThucThanhToanResponse, ThemSanPhamGioHangRequest, ThanhToanHoaDonRequest, CheckPggAndDggRequest } from '@/service/api/admin/banhang'
import SelectCustomerModal from './modal/SelectCustomerModal.vue'
import AddCustomerModal from './modal/AddCustomerModal.vue'
import SelectProductModal from './modal/SelectProductModal.vue'
import EditRecipientModal from './modal/EditRecipientModal.vue'
import VNPayModal from './modal/VNPayModal.vue'
import SePayModal from './modal/SePayModal.vue'
import BetterVoucherModal from './modal/BetterVoucherModal.vue'
import InvalidDggModal from './modal/InvalidDggModal.vue'
import QrScannerModal from './modal/QrScannerModal.vue'
import { tinhPhiVanChuyen, type ShippingFeeRequest } from '@/service/api/admin/phivanchuyen'
import { inHoaDonAPI } from '@/service/api/admin/hoadon'
import { DeleteOutlined, MinusOutlined, PlusOutlined, InfoCircleFilled } from '@vicons/antd'

const message = useMessage()
const dialog = useDialog()

function thongBaoVaInHoaDon(hoaDonId: string): Promise<boolean> {
  return new Promise((resolve) => {
    dialog.warning({
      title: 'Xác nhận in hóa đơn',
      content: 'Bạn có muốn in hóa đơn cho giao dịch này không?',
      positiveText: 'In hóa đơn',
      negativeText: 'Hủy',
      positiveButtonProps: { color: '#A88148' },
      onPositiveClick: () => {
        const loadingMsg = message.loading('Đang xuất hóa đơn...', { duration: 0 })
        inHoaDonAPI(hoaDonId)
          .then((res) => {
            const blob = new Blob([res.data], { type: 'application/pdf' })
            const url = window.URL.createObjectURL(blob)
            const link = document.createElement('a')
            link.href = url
            link.setAttribute('download', `hoa-don-${hoaDonId}.pdf`)
            document.body.appendChild(link)
            link.click()
            link.remove()
            window.URL.revokeObjectURL(url)
            resolve(true)
          })
          .catch((error: any) => {
            message.error(error.message || 'Lỗi khi in hóa đơn')
            resolve(false)
          })
          .finally(() => {
            loadingMsg.destroy()
          })
      },
      onNegativeClick: () => { resolve(false) },
      onClose: () => { resolve(false) },
      onMaskClick: () => { resolve(false) }
    })
  })
}

import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { VITE_BASE_URL_SERVER } from '@/constants/url'
import { local } from '@/utils'

let stompClient: Client | null = null;

const PRIMARY = '#A88148'
const fmt = (v: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v || 0)

const isDelivery = ref(false)
const hoaDonChoList = ref<DanhSachHoaDonChoResponse[]>([])
const loading = ref(false)
const activeHoaDonId = ref<string | null>(null)
const showAddCustomer = ref(false)
const showSelectCustomer = ref(false)
const showSelectProduct = ref(false)
const qrScannerRef = ref<InstanceType<typeof QrScannerModal> | null>(null)

const gioHangList = ref<DanhSachSanPhamGioHangResponse[]>([])

const ptttList = ref<PhuongThucThanhToanResponse[]>([])
const recipientInfo = ref<{
  hoVaTenKhachHang?: string;
  soDienThoaiKhachHang?: string;
  diaChiKhachHang?: string;
  emailKhachHang?: string;
} | null>(null)

// Phân trang giỏ hàng
const gioHangPage = ref(1)
const gioHangSize = ref(5)
const gioHangTotal = ref(0)

// Checkbox multi-delete
const selectedIds = ref<string[]>([])

// Cột N-Data-Table
const columns = computed(() => [
  {
    type: 'selection',
    disabled(row: DanhSachSanPhamGioHangResponse) {
      return false
    }
  },
  {
    title: 'STT',
    key: 'stt',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => row.orderNumber
  },
  {
    title: 'Ảnh',
    key: 'anh',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => {
      const imgNode = h(NImage, { src: row.duongDanAnh, width: 50, height: 50, objectFit: 'cover', class: 'rounded' })
      if (row.giaTriGiamGia != null) {
        const badgeNode = h('div', {
          style: 'position:absolute; top:-6px; right:-6px; background:#ef4444; color:white; font-size:10px; font-weight:700; padding:2px 4px; border-radius:4px; line-height:1.3; z-index:1;'
        }, `-${row.giaTriGiamGia}%`)
        return h('div', { style: 'position:relative; display:inline-block; width:50px; height:50px;' }, [imgNode, badgeNode])
      }
      return h('div', { style: 'display:inline-block; width:50px; height:50px;' }, [imgNode])
    }
  },
  {
    title: 'Sản phẩm',
    key: 'sanPham',
    render: (row: DanhSachSanPhamGioHangResponse) => {
      return h('div', { class: 'text-left' }, [
        h('div', { class: 'font-bold text-gray-700' }, row.tenSanPham),
        h('div', { class: 'text-xs text-400' }, `${row.maSanPhamChiTiet} - ${row.tenMauSac} - ${row.tenKichCo}`)
      ])
    }
  },
  {
    title: 'Số lượng',
    key: 'soLuong',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => {
      const isPriceChanged = row.giaTriGiamGia != null ? row.giaBan !== row.giaBanTruocGiam : row.donGia !== row.giaBan;
      const content = h('div', {
        class: 'flex items-center justify-center gap-1 shift-guard-mutate',
      }, [
        h(NButton, {
          size: 'tiny',
          circle: true,
          color: PRIMARY,
          disabled: row.soLuong <= 1,
          onClick: () => handleTangGiam(row, false)
        }, { icon: () => h(NIcon, null, { default: () => h(MinusOutlined) }) }),
        h(NTooltip, { trigger: 'hover', style: `--n-color: ${PRIMARY}; background-color: ${PRIMARY}; color: white;`, disabled: !isPriceChanged }, {
          trigger: () => h('div', { style: isPriceChanged ? 'cursor: not-allowed; display: inline-flex;' : 'display: inline-flex;' }, [
            h(NInputNumber, {
              value: getEditVal(row),
              min: 1,
              disabled: isPriceChanged,
              showButton: false,
              size: 'small',
              style: { width: '56px', textAlign: 'center' },
              themeOverrides: {
                peers: {
                  Input: {
                    borderRadius: '14px',
                    borderRadiusSmall: '14px',
                    border: `1px solid ${PRIMARY}`,
                    borderHover: `1px solid ${PRIMARY}`,
                    borderFocus: `1px solid ${PRIMARY}`,
                    boxShadowFocus: `0 0 0 2px ${PRIMARY}33`
                  }
                }
              },
              'onUpdate:value': (v: number | null) => onInputSoLuong(row, v),
              onBlur: () => handleEditSoLuong(row, getEditVal(row))
            })
          ]),
          default: () => 'Giá đã thay đổi không thể sửa số lượng'
        }),
        h(NTooltip, { trigger: 'hover', style: `--n-color: ${PRIMARY}; background-color: ${PRIMARY}; color: white;`, disabled: !isPriceChanged }, {
          trigger: () => h('div', { style: isPriceChanged ? 'cursor: not-allowed; display: inline-flex;' : 'display: inline-flex;' }, [
            h(NButton, {
              size: 'tiny',
              circle: true,
              color: PRIMARY,
              disabled: isPriceChanged,
              onClick: () => handleTangGiam(row, true)
            }, { icon: () => h(NIcon, null, { default: () => h(PlusOutlined) }) })
          ]),
          default: () => 'Giá đã thay đổi không thể tăng số lượng'
        })
      ])

      return content
    }
  },
  {
    title: 'Đơn giá',
    key: 'donGia',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => {
      // THUỘC ĐỢT GIẢM GIÁ
      if (row.giaTriGiamGia != null) {
        // Row 1: giaBanTruocGiam gạch ngang -> donGia
        const row1 = h('div', { style: 'display: flex; align-items: center; justify-content: center; gap: 4px;' }, [
          h('span', { style: 'font-size: 11px; color: #9ca3af; text-decoration: line-through;' }, fmt(row.giaBanTruocGiam)),
          h('span', { style: 'font-size: 12px; color: #9ca3af;' }, '→'),
          h('span', { style: 'font-size: 13px; color: #ef4444; font-weight: 700;' }, fmt(row.donGia))
        ])

        // Row 2: Giá đã giảm/tăng từ giaBanTruocGiam đến giaBan
        let row2 = null
        if (row.giaBan !== row.giaBanTruocGiam) {
          const isTang = row.giaBan > row.giaBanTruocGiam
          const color = isTang ? '#16a34a' : '#dc2626'
          const label = isTang ? '▲ Giá đã tăng' : '▼ Giá đã giảm'

          row2 = h('div', { style: 'text-align: center; margin-top: 4px;' }, [
            h('span', { style: `font-size: 13px; font-weight: 600; color: ${color}; margin-right: 6px;` }, label),
            h('span', { style: 'font-size: 13px; color: #000;' }, [
              h('span', {}, fmt(row.giaBanTruocGiam)),
              h('span', { style: `margin: 0 4px;` }, '→'),
              h('span', { style: `font-weight: normal;` }, fmt(row.giaBan))
            ])
          ])
        }

        return h('div', { style: 'display: flex; flex-direction: column; align-items: center; justify-content: center; line-height: 1.4;' },
          row2 ? [row1, row2] : [row1]
        )
      }

      // KHÔNG THUỘC ĐỢT GIẢM GIÁ
      // Row 1: Giá hiện tại (donGia)
      const row1 = h('div', { style: 'font-size: 14px;' }, fmt(row.donGia))

      // Row 2: Giá đã giảm/tăng từ donGia đến giaBan
      let row2 = null
      if (row.donGia !== row.giaBan) {
        const isTang = row.giaBan > row.donGia
        const color = isTang ? '#16a34a' : '#dc2626'
        const label = isTang ? '▲ Giá đã tăng' : '▼ Giá đã giảm'

        row2 = h('div', { style: 'text-align: center; margin-top: 4px;' }, [
          h('span', { style: `font-size: 13px; font-weight: 600; color: ${color}; margin-right: 6px;` }, label),
          h('span', { style: 'font-size: 13px; color: #000;' }, [
            h('span', {}, fmt(row.donGia)),
            h('span', { style: `margin: 0 4px;` }, '→'),
            h('span', { style: `font-weight: normal;` }, fmt(row.giaBan))
          ])
        ])
      }

      return h('div', { style: 'display: flex; flex-direction: column; align-items: center; justify-content: center; line-height: 1.4;' },
        row2 ? [row1, row2] : [row1]
      )
    }
  },
  {
    title: 'Thành tiền',
    key: 'thanhTien',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => h(NText, { style: `color:${PRIMARY}; font-weight:bold;` }, { default: () => fmt(row.thanhTien) })
  },
  {
    title: 'Thao tác',
    key: 'actions',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => {
      return h('div', { class: 'shift-guard-mutate' }, [
        h(NTooltip, { trigger: 'hover', style: '--n-color: #A88148; background-color: #A88148; color: white;' }, {
          trigger: () => h(NButton, { text: true, type: 'error', size: 'small', onClick: () => handleXoaMotSanPham(row) }, { default: () => h(resolveComponent('icon-park-outline-delete'), { style: { fontSize: '18px' } }) }),
          default: () => 'Xóa sản phẩm'
        })
      ])
    }
  }
])

const phieuGiamGiaData = ref<PhieuGiamGiaBanHangResponse | null>(null)
const showBetterVoucherModal = ref(false)
const newBetterVoucher = ref<any>(null)
const currentVoucherBeforeCheck = ref<any>(null)
const voucherErrorMessage = ref('')

async function fetchGoiYPgg(id: string) {
  try {
    const hd = hoaDonChoList.value.find(h => h.id === id)
    const khachHangId = hd?.idKhachHang || ''
    const res = await getGoiYPgg(id, { khachHangId })
    if (activeHoaDonId.value !== id) return
    phieuGiamGiaData.value = res.data
  } catch (error: any) {
    console.error(error)
  }
}

// Tổng tiền
const activeHoaDon = computed(() => hoaDonChoList.value.find(hd => hd.id === activeHoaDonId.value) || null)

const tongTienHang = computed(() => {
  return activeHoaDon.value?.tongTienTruocGiam || 0
})

const tienGiam = computed(() => {
  const pgg = phieuGiamGiaData.value?.phieuGiamGiaThichHopResponse
  if (!pgg) return 0
  let giam = 0
  if (pgg.loaiGiamGia === 'PHAN_TRAM') {
    giam = (tongTienHang.value * pgg.giaTriGiam) / 100
    if (pgg.giamToiDa && giam > pgg.giamToiDa) giam = pgg.giamToiDa
  } else {
    giam = pgg.giaTriGiam
  }
  if (giam > tongTienHang.value) {
    giam = tongTienHang.value
  }
  return giam
})

const phiVanChuyen = ref<number | null>(null)
const phiVanChuyenRaw = ref<string>('')

watch(phiVanChuyen, (newVal) => {
  if (newVal === null || newVal === undefined) {
    phiVanChuyenRaw.value = ''
  } else {
    phiVanChuyenRaw.value = new Intl.NumberFormat('vi-VN').format(newVal)
  }
})

const handlePhiVanChuyenUpdate = (val: string) => {
  const num = val.replace(/\D/g, '')
  if (num) {
    phiVanChuyen.value = Number(num)
    phiVanChuyenRaw.value = new Intl.NumberFormat('vi-VN').format(Number(num))
  } else {
    phiVanChuyen.value = 0
    phiVanChuyenRaw.value = ''
  }
}

const tongThanhToan = computed(() => {
  let sum = tongTienHang.value - tienGiam.value
  if (sum < 0) sum = 0

  if (isDelivery.value) {
    const phiShip = (tongTienHang.value >= 5000000) ? 0 : (phiVanChuyen.value || 0)
    sum += phiShip
  }

  return sum
})



watch(activeHoaDonId, async (newId) => {
  selectedIds.value = []
  gioHangPage.value = 1
  isSePayPaid.value = false

  // Reset các số liệu thanh toán và giao hàng
  selectedPtttId.value = null
  tienKhachDuaRaw.value = ''
  phiVanChuyen.value = null

  if (newId) {
    const hd = hoaDonChoList.value.find(h => h.id === newId)
    isDelivery.value = hd?.loaiHoaDon === 'GIAO_HANG'
  } else {
    isDelivery.value = false
  }

  if (newId) {
    await fetchGioHang(newId)
    const hd = hoaDonChoList.value.find(h => h.id === newId)
    if (hd) {
      recipientInfo.value = {
        hoVaTenKhachHang: hd.hoVaTenKhachHang,
        soDienThoaiKhachHang: hd.soDienThoaiKhachHang,
        diaChiKhachHang: hd.diaChiKhachHang,
        emailKhachHang: hd.emailKhachHang
      } as any

      if (hd.loaiHoaDon === 'GIAO_HANG' && hd.diaChiKhachHang) {
        calculateShippingFee(hd.diaChiKhachHang)
      }
    }
  } else {
    gioHangList.value = []
    recipientInfo.value = null
    phieuGiamGiaData.value = null
  }
})

async function fetchGioHang(id: string) {
  try {
    const res = await getSanPhamGioHang(id, { page: gioHangPage.value, size: gioHangSize.value })
    if (activeHoaDonId.value !== id) return
    gioHangList.value = res.items
    gioHangTotal.value = res.totalItems
    editingSoLuong.value = {}
    await fetchGoiYPgg(id)
    await fetchHoaDonCho()
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tải giỏ hàng')
  }
}

// Tăng / giảm số lượng
async function handleTangGiam(item: DanhSachSanPhamGioHangResponse, addOrSub: boolean) {
  if (!addOrSub && item.soLuong <= 1) return

  try {
    await tangGiamSoLuongSanPhamGioHang(
      { soLuong: 1, isManualEdit: false, addOrSub },
      item.id
    )
    await fetchGioHang(activeHoaDonId.value!)
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi cập nhật số lượng')
  }
}

// Map lưu giá trị đang edit tạm theo item.id
const editingSoLuong = ref<Record<string, number>>({})

function getEditVal(item: DanhSachSanPhamGioHangResponse): number {
  return editingSoLuong.value[item.id] ?? item.soLuong
}

function onInputSoLuong(item: DanhSachSanPhamGioHangResponse, v: number | null) {
  if (v === null) return
  editingSoLuong.value[item.id] = v
}

async function handleEditSoLuong(item: DanhSachSanPhamGioHangResponse, newVal: number) {
  if (!newVal || newVal < 1) {
    editingSoLuong.value[item.id] = item.soLuong
    return
  }
  if (newVal === item.soLuong) return

  try {
    await tangGiamSoLuongSanPhamGioHang(
      { soLuong: newVal, isManualEdit: true, addOrSub: true },
      item.id
    )
    delete editingSoLuong.value[item.id]
    await fetchGioHang(activeHoaDonId.value!)
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi cập nhật số lượng')
    editingSoLuong.value[item.id] = item.soLuong
  }
}

// Xóa 1 sản phẩm
function handleXoaMotSanPham(item: DanhSachSanPhamGioHangResponse) {
  dialog.warning({
    title: 'Xác nhận xóa',
    content: `Xóa "${item.tenSanPham}" khỏi giỏ hàng?`,
    positiveText: 'Xóa',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A88148' },
    onPositiveClick: async () => {
      try {
        await xoaSanPhamGioHang([item.id])
        message.success('Đã xóa sản phẩm')
        selectedIds.value = selectedIds.value.filter(i => i !== item.id)
        await fetchGioHang(activeHoaDonId.value!)
      } catch (error: any) {
        message.error(error.message || 'Lỗi khi xóa sản phẩm')
      }
    }
  })
}

// Xóa nhiều sản phẩm
function handleXoaNhieu() {
  if (selectedIds.value.length === 0) return
  dialog.warning({
    title: 'Xác nhận xóa',
    content: `Xóa ${selectedIds.value.length} sản phẩm đã chọn?`,
    positiveText: 'Xóa',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A88148' },
    onPositiveClick: async () => {
      try {
        await xoaSanPhamGioHang(selectedIds.value)
        message.success(`Đã xóa ${selectedIds.value.length} sản phẩm`)
        selectedIds.value = []
        await fetchGioHang(activeHoaDonId.value!)
      } catch (error: any) {
        message.error(error.message || 'Lỗi khi xóa sản phẩm')
      }
    }
  })
}

const customerName = computed(() => {
  if (!customerId.value) return 'Khách vãng lai'
  return activeHoaDon.value?.hoVaTenKhachHang || 'Khách vãng lai'
})
const customerPhone = computed(() => {
  if (!customerId.value) return 'Không xác định'
  return activeHoaDon.value?.soDienThoaiKhachHang || 'Không xác định'
})
const customerId = computed(() => activeHoaDon.value?.idKhachHang || null)

async function handleCustomerCreated(customer: any) {
  if (activeHoaDonId.value) {
    try {
      const res = await chonKhachHang(activeHoaDonId.value, {
        khachHangId: customer.id,
        loaiHoaDon: isDelivery.value ? 'GIAO_HANG' : 'TAI_QUAY'
      })
      if (res.data) {
        recipientInfo.value = res.data
        if (isDelivery.value && res.data.diaChiKhachHang) {
          calculateShippingFee(res.data.diaChiKhachHang);
        }
      }

      await fetchHoaDonCho()
      await fetchGoiYPgg(activeHoaDonId.value)
    } catch (e: any) {
      message.error(e.message || 'Lỗi khi gán khách hàng')
    }
  }
}

async function handleProductSelected(product: any) {
  if (!activeHoaDonId.value) {
    message.warning('Vui lòng chọn hoặc tạo hóa đơn trước')
    return
  }
  try {
    const requestData: ThemSanPhamGioHangRequest = { sanPhamChiTietId: product.id, soLuong: 1, themOrQuet: true }
    await themSanPhamGioHang(requestData, activeHoaDonId.value)
    message.success(`Đã thêm sản phẩm: ${product.tenSanPham}`)
    await fetchGioHang(activeHoaDonId.value)
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi thêm sản phẩm vào giỏ hàng')
  }
}

async function handleScanProduct(productId: string) {
  if (!activeHoaDonId.value) {
    message.warning('Vui lòng chọn hoặc tạo hóa đơn trước khi quét QR')
    return
  }
  try {
    const requestData: ThemSanPhamGioHangRequest = { sanPhamChiTietId: productId, soLuong: 1, themOrQuet: false }
    await themSanPhamGioHang(requestData, activeHoaDonId.value)
    message.success(`Quét mã QR và thêm sản phẩm thành công`)
    await fetchGioHang(activeHoaDonId.value)
  } catch (error: any) {
    message.error(error.message || 'Sản phẩm không hợp lệ hoặc lỗi khi thêm')
  }
}

const isCalculatingFee = ref(false);

async function calculateShippingFee(addressString: string) {
  try {
    isCalculatingFee.value = true;
    let province = '';
    let district = '';
    let address = '';

    // Check if it's a JSON string
    try {
      const obj = JSON.parse(addressString);
      if (obj && obj.diaChiChiTiet) {
        province = obj.tinhThanh || '';
        district = obj.phuongXa || '';
        address = obj.diaChiChiTiet || '';
      }
    } catch (e) {
      // Not JSON, fallback to split
      const parts = addressString.split(',').map(s => s.trim());
      if (parts.length >= 3) {
        province = parts[parts.length - 1];
        district = parts[parts.length - 2];
        address = parts.slice(0, parts.length - 2).join(', ');
      } else if (parts.length === 2) {
        province = parts[1];
        district = parts[0];
        address = parts[0];
      } else {
        province = addressString;
        district = addressString;
        address = addressString;
      }
    }

    const requestPayload: ShippingFeeRequest = {
      province,
      district,
      address
    };
    const feeRes = await tinhPhiVanChuyen(requestPayload);
    if (feeRes.data && feeRes.data.fee) {
      phiVanChuyen.value = feeRes.data.fee.fee;
    } else {
      phiVanChuyen.value = 28714;
    }
  } catch (e: any) {
    phiVanChuyen.value = 28714;
  } finally {
    isCalculatingFee.value = false;
  }
}

function formatAddress(addressString: string | undefined | null): string {
  if (!addressString) return 'Chưa có địa chỉ';
  try {
    const obj = JSON.parse(addressString);
    if (obj && obj.diaChiChiTiet) {
      return `${obj.diaChiChiTiet}, ${obj.phuongXa}, ${obj.tinhThanh}`;
    }
  } catch (e) {
    // Not JSON
  }
  return addressString;
}

function extractAddressFields(addressString: string | undefined | null) {
  let tinhThanh = '';
  let phuongXa = '';
  let diaChiChiTiet = '';
  if (!addressString) return { tinhThanh, phuongXa, diaChiChiTiet };

  try {
    const obj = JSON.parse(addressString);
    if (obj && obj.diaChiChiTiet) {
      tinhThanh = obj.tinhThanh || '';
      phuongXa = obj.phuongXa || '';
      diaChiChiTiet = obj.diaChiChiTiet || '';
      return { tinhThanh, phuongXa, diaChiChiTiet };
    }
  } catch (e) {
    // Nếu là string thông thường (khách hàng cũ) "diaChiChiTiet, phuongXa, tinhThanh"
    const parts = addressString.split(',').map(s => s.trim());
    if (parts.length >= 3) {
      tinhThanh = parts[parts.length - 1];
      phuongXa = parts[parts.length - 2];
      diaChiChiTiet = parts.slice(0, parts.length - 2).join(', ');
    } else {
      diaChiChiTiet = addressString;
    }
  }
  return { tinhThanh, phuongXa, diaChiChiTiet };
}

async function handleCustomerSelected(customer: any) {
  if (!activeHoaDonId.value) {
    message.warning('Vui lòng chọn hoặc tạo hóa đơn trước')
    return
  }
  try {
    const res = await chonKhachHang(activeHoaDonId.value, { khachHangId: customer.id, loaiHoaDon: isDelivery.value ? 'GIAO_HANG' : 'TAI_QUAY' })
    if (res.data) {
      recipientInfo.value = res.data
      if (isDelivery.value && res.data.diaChiKhachHang) {
        calculateShippingFee(res.data.diaChiKhachHang);
      }
    }
    message.success('Đã chọn khách hàng thành công')
    await fetchHoaDonCho()
    await fetchGoiYPgg(activeHoaDonId.value)
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi chọn khách hàng')
  }
}

async function handleGuestCustomer() {
  if (!activeHoaDonId.value) {
    message.warning('Vui lòng chọn hoặc tạo hóa đơn trước')
    return
  }
  try {
    await defaultKhachHangLai(activeHoaDonId.value)
    message.success('Đã chọn khách vãng lai')
    await fetchHoaDonCho(false) // Reload nhưng giữ nguyên activeHoaDonId
    
    // Ép cập nhật local data để UI render lại ngay lập tức
    const hd = hoaDonChoList.value.find(h => h.id === activeHoaDonId.value)
    if (hd) {
      hd.hoVaTenKhachHang = null
      hd.soDienThoaiKhachHang = null
      hd.diaChiKhachHang = null
      hd.emailKhachHang = null
      hd.idKhachHang = null
    }

    if (isDelivery.value) {
      recipientInfo.value = null
      phiVanChuyen.value = 0
    }
    
    await fetchGoiYPgg(activeHoaDonId.value)
    recipientInfo.value = null
    phiVanChuyen.value = null
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi chọn khách vãng lai')
  }
}

watch(isDelivery, async (val) => {
  const hd = hoaDonChoList.value.find(h => h.id === activeHoaDonId.value)
  const isCurrentlyDelivery = hd?.loaiHoaDon === 'GIAO_HANG'

  if (val === isCurrentlyDelivery) return; // Ngăn gọi API khi chỉ đổi tab hoặc load dữ liệu ban đầu

  if (!val) {
    const codPttt = ptttList.value.find(pt => {
      const name = pt.tenPhuongThuc?.toLowerCase() || '';
      return name.includes('cod') || name.includes('thanh toán khi nhận hàng');
    });
    if (codPttt && selectedPtttId.value === codPttt.id) {
      selectedPtttId.value = null;
    }
  }

  if (activeHoaDonId.value) {
    try {
      if (customerId.value) {
        const res = await chonKhachHang(activeHoaDonId.value, { khachHangId: customerId.value, loaiHoaDon: val ? 'GIAO_HANG' : 'TAI_QUAY' })
        if (res.data) {
          recipientInfo.value = res.data
          if (val && res.data.diaChiKhachHang) {
            calculateShippingFee(res.data.diaChiKhachHang);
          }
        }
      } else {
        await updateLoaiHoaDon(activeHoaDonId.value, val ? 'GIAO_HANG' : 'TAI_QUAY')
      }

      if (hd) hd.loaiHoaDon = val ? 'GIAO_HANG' : 'TAI_QUAY'
    } catch (e: any) {
      message.error(e.message || 'Lỗi cập nhật loại hóa đơn')
    }
  }
})

async function fetchHoaDonCho(autoSelectNext = true) {
  try {
    loading.value = true
    const res = await getAllHoaDonCho()
    hoaDonChoList.value = res

    const queryId = route.query.id as string
    if (queryId && res.some(hd => hd.id === queryId)) {
      activeHoaDonId.value = queryId
      router.replace({ query: {} })
    } else if (autoSelectNext) {
      // Kiểm tra xem activeHoaDonId hiện tại có còn trong danh sách không
      const isExist = res.some(hd => hd.id === activeHoaDonId.value)
      if (!isExist) {
        activeHoaDonId.value = res.length > 0 ? res[0].id : null
      }
    }
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tải danh sách hóa đơn chờ')
  } finally {
    loading.value = false
  }
}

// Reset toàn bộ dữ liệu sau khi thanh toán xong
async function resetSauThanhToan() {
  // Reset ID hóa đơn đang chọn
  activeHoaDonId.value = null

  // Reset giỏ hàng
  gioHangList.value = []
  gioHangTotal.value = 0
  gioHangPage.value = 1
  selectedIds.value = []
  editingSoLuong.value = {}

  // Reset thông tin thanh toán
  selectedPtttId.value = null
  tienKhachDuaRaw.value = ''
  phiVanChuyen.value = null
  isDelivery.value = false

  // Reset giảm giá
  phieuGiamGiaData.value = null

  // Reset thông tin người nhận về mặc định khách vãng lai
  recipientInfo.value = null

  // Reload danh sách hóa đơn chờ, không tự chọn tiếp
  await fetchHoaDonCho(false)
}

async function handleTaoHoaDonMoi() {
  try {
    loading.value = true
    await taoHoaDonCho()
    message.success('Tạo hóa đơn mới thành công')
    await fetchHoaDonCho()
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tạo hóa đơn mới')
  } finally {
    loading.value = false
  }
}

function selectHoaDon(id: string) {
  activeHoaDonId.value = id
}

function handleXoaHoaDon(hd: DanhSachHoaDonChoResponse) {
  dialog.warning({
    title: 'Xác nhận xóa',
    content: `Bạn có chắc chắn muốn xóa hóa đơn chờ ${hd.maHoaDon}?`,
    positiveText: 'Xóa',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A88148' },
    onPositiveClick: async () => {
      try {
        loading.value = true
        await xoaHoaDonCho(hd.id)
        message.success(`Đã xóa hóa đơn ${hd.maHoaDon}`)
        if (activeHoaDonId.value === hd.id) activeHoaDonId.value = null
        await fetchHoaDonCho()
      } catch (error: any) {
        message.error(error.message || 'Lỗi khi xóa hóa đơn')
      } finally {
        loading.value = false
      }
    }
  })
}

async function fetchPTTT() {
  try {
    const res = await getAllPTTT()
    ptttList.value = res.data || []
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tải phương thức thanh toán')
  }
}

const filteredPtttList = computed(() => {
  if (isDelivery.value) {
    return ptttList.value;
  }
  return ptttList.value.filter(pt => {
    const name = pt.tenPhuongThuc?.toLowerCase() || '';
    return !name.includes('cod') && !name.includes('thanh toán khi nhận hàng');
  });
});

const selectedPtttId = ref<string | null>(null)
const isCOD = computed(() => {
  const pttt = ptttList.value.find(p => p.id === selectedPtttId.value)
  const name = pttt?.tenPhuongThuc?.toLowerCase() || ''
  return name.includes('cod') || name.includes('thanh toán khi nhận hàng')
})
const tienKhachDuaRaw = ref<string>('')

const tienKhachDua = computed(() => {
  const val = tienKhachDuaRaw.value.replace(/\D/g, '')
  return val ? Number(val) : null
})

const handleTienKhachDuaUpdate = (val: string) => {
  const num = val.replace(/\D/g, '')
  if (num) {
    tienKhachDuaRaw.value = new Intl.NumberFormat('vi-VN').format(Number(num))
  } else {
    tienKhachDuaRaw.value = ''
  }
}

watch(selectedPtttId, () => {
  if (isTienMatOnly.value) {
    tienKhachDuaRaw.value = new Intl.NumberFormat('vi-VN').format(tongThanhToan.value)
  } else {
    tienKhachDuaRaw.value = ''
  }
})

const isTienMatOnly = computed(() => {
  const pttt = ptttList.value.find(p => p.id === selectedPtttId.value)
  return pttt && pttt.tenPhuongThuc?.toLowerCase() === 'tiền mặt'
})

const isCaHai = computed(() => {
  const pttt = ptttList.value.find(p => p.id === selectedPtttId.value)
  return pttt && (pttt.tenPhuongThuc?.toLowerCase().includes('tiền mặt & chuyển khoản') || pttt.tenPhuongThuc?.toLowerCase().includes('tiền mặt và chuyển khoản') || pttt.tenPhuongThuc?.toLowerCase().includes('tiền mặt & ck'))
})

const isTienMatSelected = computed(() => isTienMatOnly.value || isCaHai.value)

const tienThua = computed(() => {
  if (tienKhachDua.value == null) return -tongThanhToan.value
  return tienKhachDua.value - tongThanhToan.value
})

const showVNPayModal = ref(false)
const showSePayModal = ref(false)
const isSePayPaid = ref(false)

watch(tongThanhToan, (newVal, oldVal) => {
  if (oldVal !== undefined && newVal !== oldVal) {
    if (showVNPayModal.value || showSePayModal.value) {
      showVNPayModal.value = false
      showSePayModal.value = false
      message.warning('Tổng tiền hóa đơn đã thay đổi (có thể do hết lượt dùng Phiếu giảm giá, hoặc Đợt giảm giá hoặc thay đổi giỏ hàng). Vui lòng xác nhận thanh toán lại để tạo mã QR mới!', { duration: 7000 })
    }
  }
})

const handleVNPayConfirm = async () => {
  if (!activeHoaDonId.value || !selectedPtttId.value) return

  try {
    loading.value = true
    let tMat = 0;
    let tCk = 0;
    if (isCaHai.value) {
      tMat = tienKhachDua.value || 0;
      tCk = tongThanhToan.value - tMat;
    } else if (isTienMatOnly.value) {
      tMat = tongThanhToan.value;
    } else {
      tCk = tongThanhToan.value;
    }

    const addrData = extractAddressFields(recipientInfo.value?.diaChiKhachHang)

    const requestData: ThanhToanHoaDonRequest = {
      phuongThucThanhToanId: selectedPtttId.value!,
      phiVanChuyen: (isDelivery.value && tongTienHang.value >= 5000000) ? null : (phiVanChuyen.value || 0),
      phieuGiamGiaId: phieuGiamGiaData.value?.phieuGiamGiaThichHopResponse?.id || null,
      soTienGiamGia: tienGiam.value,
      loaiHoaDon: isDelivery.value ? 'GIAO_HANG' : 'TAI_QUAY',
      tienMat: isCaHai.value || isTienMatOnly.value ? tMat : null,
      tienCk: isCaHai.value || !isTienMatOnly.value ? tCk : null,
      caHai: isCaHai.value,
      tinhThanh: addrData.tinhThanh,
      phuongXa: addrData.phuongXa,
      diaChiChiTiet: addrData.diaChiChiTiet,
      tongTienHangFrontend: tongTienHang.value
    }

    try {
      await checkThongTin(activeHoaDonId.value, requestData)
    } catch (error: any) {
      if (error.message === 'PRICE_CHANGED') {
        showVNPayModal.value = false;
        dggErrorDataRef.value = null;
        voucherErrorMessage.value = 'Giá sản phẩm đã thay đổi do Đợt giảm giá đã thay đổi. Giỏ hàng sẽ được cập nhật lại!';
        showInvalidDggModal.value = true;
      } else {
        message.error(error.message || 'Lỗi kiểm tra thông tin thanh toán')
      }
      loading.value = false
      return
    }

    await thanhToan(activeHoaDonId.value, requestData)

    const completedId = activeHoaDonId.value;
    let isPrinted = false;
    if (completedId) {
      isPrinted = await thongBaoVaInHoaDon(completedId);
    }
    if (isPrinted) {
      message.success('Thanh toán và in hóa đơn thành công')
    } else {
      message.success('Thanh toán thành công')
    }
    await resetSauThanhToan()
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi thanh toán')
  } finally {
    loading.value = false
  }
}

const showEditRecipientModal = ref(false)

const handleSaveRecipient = async (formData: any) => {
  // Gán tạm data từ form sang recipientInfo để hiển thị trên UI
  if (!recipientInfo.value) {
    recipientInfo.value = {
      hoVaTenKhachHang: '',
      soDienThoaiKhachHang: '',
      diaChiKhachHang: '',
      emailKhachHang: ''
    } as any
  }

  if (recipientInfo.value) {
    recipientInfo.value.hoVaTenKhachHang = formData.name
    recipientInfo.value.soDienThoaiKhachHang = formData.phone
    recipientInfo.value.emailKhachHang = formData.email
    if (formData.addressString) {
      recipientInfo.value.diaChiKhachHang = formData.addressString
    }
  }

  if (isDelivery.value && formData.addressString) {
    await calculateShippingFee(formData.addressString)
  }
  await fetchHoaDonCho()
}

const isXacNhanDisabled = computed(() => {
  if (isCalculatingFee.value) return true
  if (!activeHoaDonId.value) return true
  if (gioHangList.value.length === 0) return true
  if (!selectedPtttId.value) return true

  // Nếu giao hàng: bắt buộc phải có họ tên, sđt, địa chỉ
  if (isDelivery.value) {
    if (!recipientInfo.value?.hoVaTenKhachHang?.trim()) return true
    if (!recipientInfo.value?.soDienThoaiKhachHang?.trim()) return true
    if (!recipientInfo.value?.diaChiKhachHang?.trim()) return true
  }

  if (isCaHai.value) {
    if (tienKhachDua.value == null || tienKhachDua.value <= 0 || tienKhachDua.value >= tongThanhToan.value) return true
  } else if (isTienMatOnly.value) {
    if (tienKhachDua.value == null || tienKhachDua.value < tongThanhToan.value) return true
  }
  return false
})

function handleXacNhanThanhToan() {
  if (gioHangList.value.length === 0) {
    message.warning('Vui lòng thêm ít nhất một sản phẩm vào giỏ hàng')
    return
  }

  if (!selectedPtttId.value) {
    message.warning('Vui lòng chọn phương thức thanh toán')
    return
  }

  if (isDelivery.value) {
    if (!recipientInfo.value?.hoVaTenKhachHang?.trim()) {
      message.warning('Vui lòng nhập họ tên người nhận')
      return
    }
    if (!recipientInfo.value?.soDienThoaiKhachHang?.trim()) {
      message.warning('Vui lòng nhập số điện thoại người nhận')
      return
    }
    if (!recipientInfo.value?.diaChiKhachHang?.trim()) {
      message.warning('Vui lòng nhập địa chỉ giao hàng')
      return
    }
  }

  dialog.warning({
    title: isCOD.value ? 'Xác nhận đặt hàng' : 'Xác nhận thanh toán',
    content: isCOD.value ? 'Bạn có chắc chắn muốn đặt hàng không?' : 'Bạn có chắc chắn muốn thanh toán hóa đơn này?',
    positiveText: isCOD.value ? 'Đặt hàng' : 'Thanh toán',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A88148' },
    onPositiveClick: async () => {
      if (!activeHoaDonId.value) return

      try {
        loading.value = true

        const currentPggId = phieuGiamGiaData.value?.phieuGiamGiaThichHopResponse?.id
        const currentPgg = phieuGiamGiaData.value?.phieuGiamGiaThichHopResponse

        let voucherError = ''
        let dggErrorData = null
        let pggErrorVoucher = null

        const dggIds = gioHangList.value
          .flatMap(item => {
            if (Array.isArray(item.dggId)) return item.dggId;
            if (typeof item.dggId === 'string') return [item.dggId];
            return [];
          })
          .filter(Boolean) as string[];

        const requestData: CheckPggAndDggRequest = {
          dggId: [...new Set(dggIds)]
        };

        if (currentPggId) {
          try {
            const checkRes: any = await checkPgg(currentPggId)
            if (checkRes) {
              const pggLatest = checkRes
              if (pggLatest.giaTriGiamToiThieu != null && tongTienHang.value < pggLatest.giaTriGiamToiThieu) {
                if (currentPgg && currentPgg.giaTriGiamToiThieu !== pggLatest.giaTriGiamToiThieu) {
                  voucherError = `${pggLatest.maPhieuGiamGia} đã thay đổi giá trị hóa đơn tối thiểu (từ ${fmt(currentPgg.giaTriGiamToiThieu)} lên ${fmt(pggLatest.giaTriGiamToiThieu)}), đơn hàng không còn đủ điều kiện!`
                  pggErrorVoucher = pggLatest
                } else {
                  message.warning(`Đơn hàng không đủ điều kiện (chưa đạt mức tối thiểu ${fmt(pggLatest.giaTriGiamToiThieu)}) để áp dụng mã ${pggLatest.maPhieuGiamGia}. Vui lòng gỡ mã!`)
                  loading.value = false
                  return
                }
              }
            }
          } catch (err: any) {
            voucherError = err.message || err.toString()
          }
        }

        if (requestData.dggId && requestData.dggId.length > 0) {
          try {
            await checkDgg(requestData)
          } catch (err: any) {
            if (err.data && err.data.maDotGiamGia) {
              dggErrorData = err.data;
              voucherError = err.message || 'Đợt giảm giá không hợp lệ';
            } else {
              voucherError = err.message || err.toString()
            }
          }
        }

        const hd = hoaDonChoList.value.find(h => h.id === activeHoaDonId.value)
        const khachHangId = hd?.idKhachHang || ''
        const res = await getGoiYPgg(activeHoaDonId.value, { khachHangId })
        const latestBestPgg = res.data?.phieuGiamGiaThichHopResponse

        if (dggErrorData) {
          dggErrorDataRef.value = dggErrorData
          voucherErrorMessage.value = voucherError
          showInvalidDggModal.value = true
          loading.value = false
          return
        }

        const isSamePggButChanged = latestBestPgg && currentPgg && latestBestPgg.id === currentPgg.id && (
          latestBestPgg.giaTriGiam !== currentPgg.giaTriGiam ||
          latestBestPgg.loaiGiamGia !== currentPgg.loaiGiamGia ||
          latestBestPgg.doiTuongApDung !== currentPgg.doiTuongApDung ||
          latestBestPgg.giamToiDa !== currentPgg.giamToiDa ||
          latestBestPgg.giaTriGiamToiThieu !== currentPgg.giaTriGiamToiThieu
        );

        if (!latestBestPgg && currentPgg && !voucherError) {
          voucherError = 'Phiếu giảm giá hiện tại không còn đủ điều kiện áp dụng cho đơn hàng này!'
        }

        if (voucherError || (latestBestPgg && (!currentPgg || latestBestPgg.id !== currentPgg.id || isSamePggButChanged))) {
          // Có voucher lỗi hoặc có voucher tốt hơn, hoặc voucher hiện tại bị thay đổi giá trị -> Hiển thị modal
          newBetterVoucher.value = latestBestPgg || null
          currentVoucherBeforeCheck.value = currentPgg
          voucherErrorMessage.value = voucherError
          showBetterVoucherModal.value = true
          loading.value = false
          return // Ngưng luồng thanh toán hiện tại
        }
      } catch (e: any) {
        console.error('Lỗi khi kiểm tra PGG:', e)
        loading.value = false
        return
      }

      // Tiếp tục thanh toán với voucher hiện tại
      return processThanhToan(phieuGiamGiaData.value?.phieuGiamGiaThichHopResponse?.id || null, tienGiam.value)
    }
  })
}

async function processThanhToan(finalPggId: string | null, finalTienGiam: number) {
  if (!activeHoaDonId.value) return

  let tMat = 0;
  let tCk = 0;
  if (isCaHai.value) {
    tMat = tienKhachDua.value || 0;
    tCk = tongThanhToan.value - tMat;
  } else if (isTienMatOnly.value) {
    tMat = tongThanhToan.value;
  } else {
    tCk = tongThanhToan.value;
  }

  const currentPgg = phieuGiamGiaData.value?.phieuGiamGiaThichHopResponse;
  const addrData = extractAddressFields(recipientInfo.value?.diaChiKhachHang)

  const requestData: ThanhToanHoaDonRequest = {
    phuongThucThanhToanId: selectedPtttId.value!,
    phiVanChuyen: (isDelivery.value && tongTienHang.value >= 5000000) ? null : (phiVanChuyen.value || 0),
    phieuGiamGiaId: finalPggId,
    soTienGiamGia: finalTienGiam,
    giaTriGiam: currentPgg?.giaTriGiam || null,
    giamToiDa: currentPgg?.giamToiDa || null,
    giaTriGiamToiThieu: currentPgg?.giaTriGiamToiThieu || null,
    loaiGiamGia: currentPgg?.loaiGiamGia || null,
    doiTuongApDung: currentPgg?.doiTuongApDung || null,
    loaiHoaDon: isDelivery.value ? 'GIAO_HANG' : 'TAI_QUAY',
    tienMat: isCaHai.value || isTienMatOnly.value ? tMat : null,
    tienCk: isCaHai.value || !isTienMatOnly.value ? tCk : null,
    caHai: isCaHai.value,
    tinhThanh: addrData.tinhThanh,
    phuongXa: addrData.phuongXa,
    diaChiChiTiet: addrData.diaChiChiTiet,
    tongTienHangFrontend: tongTienHang.value
  }

  try {
    loading.value = true
    await checkThongTin(activeHoaDonId.value, requestData)
  } catch (error: any) {
    if (error.message === 'PRICE_CHANGED') {
      dggErrorDataRef.value = null;
      voucherErrorMessage.value = 'Giá sản phẩm đã thay đổi do Đợt giảm giá đã thay đổi. Giỏ hàng sẽ được cập nhật lại!';
      showInvalidDggModal.value = true;
    } else {
      message.error(error.message || 'Lỗi kiểm tra thông tin thanh toán')
    }
    loading.value = false
    return
  }

  const pttt = ptttList.value.find(p => p.id === selectedPtttId.value)
  if (pttt && pttt.tenPhuongThuc?.toLowerCase().includes('vietqr')) {
    loading.value = false
    showSePayModal.value = true
    return
  } else if (pttt && (pttt.tenPhuongThuc?.toLowerCase().includes('vnpay') || pttt.tenPhuongThuc?.toLowerCase().includes('chuyển khoản') || pttt.tenPhuongThuc?.toLowerCase().includes('ck'))) {
    loading.value = false
    showVNPayModal.value = true
    return
  }

  try {
    await thanhToan(activeHoaDonId.value, requestData)

    const completedId = activeHoaDonId.value;
    let isPrinted = false;
    if (completedId) {
      isPrinted = await thongBaoVaInHoaDon(completedId);
    }
    if (isPrinted) {
      message.success(isCOD.value ? 'Đặt hàng và in hóa đơn thành công' : 'Thanh toán và in hóa đơn thành công')
    } else {
      message.success(isCOD.value ? 'Đặt hàng thành công' : 'Thanh toán thành công')
    }
    await resetSauThanhToan()
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi thanh toán')
  } finally {
    loading.value = false
  }
}

function onKeepOldVoucher() {
  showBetterVoucherModal.value = false
  processThanhToan(currentVoucherBeforeCheck.value?.id || null, tienGiam.value)
}

function onUseNewVoucher() {
  showBetterVoucherModal.value = false
  if (phieuGiamGiaData.value) {
    phieuGiamGiaData.value.phieuGiamGiaThichHopResponse = newBetterVoucher.value
  }

  message.create('Giá trị đơn hàng đã thay đổi. Vui lòng kiểm tra lại số tiền trước khi thanh toán!', {
    icon: () => h(NIcon, { color: PRIMARY }, { default: () => h(InfoCircleFilled) })
  })
}

function onRemoveAndContinue() {
  showBetterVoucherModal.value = false
  if (phieuGiamGiaData.value) {
    phieuGiamGiaData.value.phieuGiamGiaThichHopResponse = null
  }

  message.create('Giá trị đơn hàng đã thay đổi. Vui lòng kiểm tra lại số tiền trước khi thanh toán!', {
    icon: () => h(NIcon, { color: PRIMARY }, { default: () => h(InfoCircleFilled) })
  })
}

function onDggContinue() {
  showInvalidDggModal.value = false
  // Lấy lại giỏ hàng để cập nhật lại giá nếu BE đã xoá dgg của sản phẩm (nếu có)
  if (activeHoaDonId.value) {
    fetchHoaDonCho(false)
    fetchGioHang(activeHoaDonId.value)
  }
}

onMounted(() => {
  document.body.classList.add('hide-back-top')
  fetchHoaDonCho()
  fetchPTTT()

  const token = local.get('accessToken') || ''
  stompClient = new Client({
    webSocketFactory: () => new SockJS(`${VITE_BASE_URL_SERVER}/ws`),
    reconnectDelay: 5000,
    connectHeaders: {
      Authorization: `Bearer ${token}`
    },
    onConnect: () => {
      stompClient?.subscribe('/topic/ban-hang', (messageStr) => {
        if (messageStr.body === 'update') {
          if (!loading.value) {
            fetchHoaDonCho(false)
            if (activeHoaDonId.value) {
              fetchGioHang(activeHoaDonId.value)
            }
          }
        }
      })
      stompClient?.subscribe('/topic/vnpay-sync', (messageStr) => {
        try {
          const data = JSON.parse(messageStr.body);
          if (activeHoaDon.value && data.orderCode === activeHoaDon.value.maHoaDon) {
            if (data.action === 'CLOSE' || data.action === 'SUCCESS') {
              if (showVNPayModal.value) {
                showVNPayModal.value = false;
                if (data.action === 'SUCCESS') {
                  const completedId = activeHoaDonId.value;
                  if (completedId) {
                    loading.value = true;
                    thongBaoVaInHoaDon(completedId).then((isPrinted) => {
                      if (isPrinted) {
                        message.success('Thanh toán và in hóa đơn thành công!');
                      } else {
                        message.success('Thanh toán thành công!');
                      }
                      resetSauThanhToan();
                      loading.value = false;
                    })
                  }
                }
              }
            }
          }
        } catch (e) { }
      })
      stompClient?.subscribe('/topic/sepay-sync', (messageStr) => {
        const orderCode = messageStr.body;
        if (activeHoaDon.value && orderCode === activeHoaDon.value.maHoaDon) {
          isSePayPaid.value = true;
          message.success('Đã nhận được thanh toán từ SePay!');
        }
      })
    }
  })
  stompClient.activate()
})

onUnmounted(() => {
  document.body.classList.remove('hide-back-top')
  if (stompClient) {
    stompClient.deactivate()
  }
})
const dggErrorDataRef = ref<any>(null)
const showInvalidDggModal = ref(false)
</script>

<template>
  <div>
    <AddCustomerModal v-model:show="showAddCustomer" @created="handleCustomerCreated" />
    <SelectCustomerModal v-model:show="showSelectCustomer" @selected="handleCustomerSelected" />
    <SelectProductModal v-model:show="showSelectProduct" @selected="handleProductSelected" />
    <VNPayModal v-model:show="showVNPayModal" :amount="isCaHai ? (tongThanhToan - (tienKhachDua || 0)) : tongThanhToan"
      :order-code="activeHoaDon?.maHoaDon || ''" :customer-name="activeHoaDon?.hoVaTenKhachHang || 'Khách vãng lai'"
      :customer-phone="activeHoaDon?.soDienThoaiKhachHang || ''"
      :customer-address="formatAddress(recipientInfo?.diaChiKhachHang) || formatAddress(activeHoaDon?.diaChiKhachHang) || ''"
      :customer-email="activeHoaDon?.emailKhachHang || ''" :delivery-type="isDelivery ? 'Giao hàng' : 'Tại quầy'"
      :shipping-fee="isDelivery ? (phiVanChuyen || 0) : 0"
      :discount-voucher="phieuGiamGiaData?.phieuGiamGiaThichHopResponse?.maPhieuGiamGia || ''" :discount-description="phieuGiamGiaData?.phieuGiamGiaThichHopResponse ?
        `${phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia === 'PHAN_TRAM' ? phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiam + '%' : (phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiam.toLocaleString('vi-VN') + ' đ')} - ${phieuGiamGiaData.phieuGiamGiaThichHopResponse.doiTuongApDung === 'CA_NHAN' ? 'Cá nhân' : 'Công khai'}`
        : ''" :discount-amount="tienGiam" :total-before-discount="tongTienHang" :total-after-discount="tongThanhToan"
      @confirm-payment="handleVNPayConfirm" />
    <InvalidDggModal v-model:show="showInvalidDggModal" :dgg-error-data="dggErrorDataRef"
      :error-message="voucherErrorMessage" @continue="onDggContinue" />
    <BetterVoucherModal v-model:show="showBetterVoucherModal" :current-voucher="currentVoucherBeforeCheck"
      :new-voucher="newBetterVoucher" :tong-tien-hang="tongTienHang" :error-message="voucherErrorMessage"
      @keep-old="onKeepOldVoucher" @use-new="onUseNewVoucher" @remove-and-continue="onRemoveAndContinue" />
    <div class="p-4 bg-gray-50/50 min-h-screen">
      <div class="mb-4">
        <h1 class="text-2xl font-bold text-black">Bán hàng tại quầy</h1>
      </div>
      <div class="flex flex-col lg:flex-row gap-4">
        <!-- Cột Trái (70%) -->
        <div class="w-full lg:w-[70%]">
          <n-space vertical size="large">
            <!-- Hóa đơn chờ -->
            <n-card size="small" style="height: 196px;" :segmented="{ content: true, footer: 'soft' }">
              <template #header>
                <n-text class="font-bold text-lg text-black">Hóa đơn chờ</n-text>
              </template>
              <template #header-extra>
                <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <n-button class="shift-guard-mutate" @click="handleTaoHoaDonMoi" :loading="loading"
                      style="background-color: #A88148; border: none; color: white; border-radius: 6px; padding: 0 12px; height: 36px;">
                      <template #icon>
                        <icon-park-outline-plus style="color: white; font-size: 16px;" />
                      </template>
                    </n-button>
                  </template>
                  Tạo hóa đơn mới
                </n-tooltip>
              </template>
              <!-- Danh sách hóa đơn chờ -->
              <div class="flex gap-4 overflow-x-auto pb-2 min-h-[90px]">
                <template v-if="hoaDonChoList.length > 0">
                  <div v-for="hd in hoaDonChoList" :key="hd.id" @click="selectHoaDon(hd.id)"
                    class="w-[200px] p-3 border rounded-md relative cursor-pointer transition-colors flex-shrink-0"
                    :style="activeHoaDonId === hd.id ? 'border-color: #A88148; background-color: #FDF9F1;' : 'border-color: #e5e7eb; background-color: #ffffff;'">
                    <div class="flex justify-between items-center mb-2">
                      <span class="font-bold text-sm"
                        :style="activeHoaDonId === hd.id ? 'color: #A88148;' : 'color: #374151;'">
                        {{ hd.maHoaDon }}
                      </span>
                      <n-button class="shift-guard-mutate" text type="error" size="tiny"
                        @click.stop="handleXoaHoaDon(hd)">
                        <icon-park-outline-delete />
                      </n-button>
                    </div>
                    <n-tag type="warning" size="small" :bordered="false" class="mb-2">
                      Chờ xử lý
                    </n-tag>
                    <div class="text-xs text-gray-500">{{ hd.soLuongSanPham || 0 }} sản phẩm</div>
                  </div>
                </template>
                <template v-else>
                  <div class="flex items-center justify-center w-full h-full min-h-[90px]">
                    <n-empty description="Chưa có hóa đơn chờ nào" />
                  </div>
                </template>
              </div>
            </n-card>

            <!-- Giỏ hàng -->
            <n-card size="small" :segmented="{ content: true, footer: 'soft' }" class="min-h-[500px]">
              <template #header>
                <n-text class="font-bold text-lg text-black">Giỏ hàng</n-text>
              </template>
              <template #header-extra>
                <n-space class="shift-guard-mutate">
                  <!-- Nút xóa nhiều — chỉ hiện khi có item được chọn -->
                  <n-tooltip v-if="selectedIds.length > 0" trigger="hover"
                    style="--n-color: #A88148; background-color: #A88148; color: white;">
                    <template #trigger>
                      <n-button @click="handleXoaNhieu"
                        style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; padding: 0 12px; height: 36px;">
                        <template #icon>
                          <NIcon>
                            <DeleteOutlined />
                          </NIcon>
                        </template>
                      </n-button>
                    </template>
                    Xóa {{ selectedIds.length }} sản phẩm đã chọn
                  </n-tooltip>
                  <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                    <template #trigger>
                      <n-button @click="showSelectProduct = true"
                        style="background-color: #A88148; border: none; color: white; border-radius: 6px; padding: 0 12px; height: 36px;">
                        <template #icon><icon-park-outline-shopping-cart /></template>
                      </n-button>
                    </template>
                    Chọn sản phẩm
                  </n-tooltip>
                  <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                    <template #trigger>
                      <n-button @click="qrScannerRef?.openModal()"
                        style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; padding: 0 12px; height: 36px;">
                        <template #icon><icon-park-outline-scan-code /></template>
                      </n-button>
                    </template>
                    Quét QR
                  </n-tooltip>
                </n-space>
              </template>

              <div v-if="gioHangList.length === 0" class="flex-center h-[350px]">
                <n-empty description="Không có sản phẩm nào trong giỏ hàng" />
              </div>
              <div v-else>
                <n-data-table :columns="columns" :data="gioHangList" :row-key="row => row.id"
                  v-model:checked-row-keys="selectedIds" :bordered="true" :single-line="false" striped size="small" />

                <!-- Phân trang 3 cột -->
                <div class="flex items-center justify-between w-full mt-3 px-1">
                  <span class="text-sm text-gray-500">Tổng {{ gioHangTotal }} sản phẩm</span>
                  <n-pagination v-model:page="gioHangPage" :page-count="Math.ceil(gioHangTotal / gioHangSize)"
                    :page-size="gioHangSize" :page-slot="5" :show-size-picker="false"
                    @update:page="fetchGioHang(activeHoaDonId!)" />
                  <n-select v-model:value="gioHangSize" :options="[
                    { label: '5 / trang', value: 5 },
                    { label: '10 / trang', value: 10 },
                    { label: '20 / trang', value: 20 },
                  ]" size="small" style="width: 120px;"
                    @update:value="(s: number) => { gioHangSize = s; gioHangPage = 1; fetchGioHang(activeHoaDonId!) }" />
                </div>
              </div>
            </n-card>

            <!-- Thông tin người nhận (hiển thị khi Giao hàng) -->
            <n-card v-if="isDelivery" size="small" :segmented="{ content: true, footer: 'soft' }">
              <template #header>
                <div class="flex justify-between items-center w-full">
                  <n-text class="font-bold text-lg text-black">Thông tin người nhận</n-text>
                  <n-button class="shift-guard-mutate" color="#A88148" ghost
                    style="border-radius: 6px; height: 32px; padding: 0 12px; font-weight: 500;"
                    @click="showEditRecipientModal = true">Chỉnh sửa</n-button>
                </div>
              </template>
              <div class="grid grid-cols-1 lg:grid-cols-3 gap-4 bg-gray-50/50 p-4 rounded-md border border-gray-100">
                <div class="flex items-start gap-2">
                  <icon-park-outline-user class="text-black mt-1" />
                  <div>
                    <span class="text-black text-sm">Họ tên:</span>
                    <span class="font-medium ml-1 text-sm ">
                      {{ recipientInfo?.hoVaTenKhachHang || 'Chưa cập nhật' }}
                    </span>
                  </div>
                </div>
                <div class="flex items-start gap-2">
                  <icon-park-outline-phone-telephone class="text-black mt-1" />
                  <div>
                    <span class="text-black text-sm">Điện thoại:</span>
                    <span class="font-medium ml-1 text-sm ">
                      {{ recipientInfo?.soDienThoaiKhachHang || 'Chưa cập nhật' }}
                    </span>
                  </div>
                </div>
                <div class="flex items-start gap-2">
                  <icon-park-outline-mail class="text-black mt-1" />
                  <div>
                    <span class="text-black text-sm">Email:</span>
                    <span class="font-medium ml-1 text-sm ">
                      {{ recipientInfo?.emailKhachHang || 'Chưa cập nhật' }}
                    </span>
                  </div>
                </div>
                <div class="flex items-start gap-2 col-span-1 lg:col-span-3">
                  <icon-park-outline-local-two class="text-black mt-1" />
                  <div class="flex flex-wrap items-baseline gap-1">
                    <span class="text-black text-sm">Địa chỉ:</span>
                    <span class="font-medium text-sm ">
                      {{ formatAddress(recipientInfo?.diaChiKhachHang) }}
                    </span>
                  </div>
                </div>
              </div>
            </n-card>

          </n-space>
        </div>

        <!-- Cột Phải (30%) -->
        <div class="w-full lg:w-[30%]">
          <n-space vertical size="large">
            <!-- Khách hàng -->
            <n-card size="small" style="height: 196px;" :segmented="{ content: true, footer: 'soft' }">
              <template #header>
                <div class="flex justify-between items-center w-full">
                  <n-text class="font-bold text-lg text-black">Khách hàng</n-text>
                  <div class="flex gap-2 shift-guard-mutate">
                    <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                      <template #trigger>
                        <n-button @click="handleGuestCustomer"
                          style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; padding: 0 8px; height: 32px;">
                          <template #icon>
                            <icon-park-outline-user />
                          </template>
                        </n-button>
                      </template>
                      Khách vãng lai
                    </n-tooltip>
                    <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                      <template #trigger>
                        <n-button @click="showSelectCustomer = true"
                          style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; padding: 0 8px; height: 32px;">
                          <template #icon>
                            <icon-park-outline-search />
                          </template>
                        </n-button>
                      </template>
                      Chọn khách hàng
                    </n-tooltip>
                    <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                      <template #trigger>
                        <n-button @click="showAddCustomer = true"
                          style="background-color: #A88148; border: none; color: white; border-radius: 6px; padding: 0 8px; height: 32px;">
                          <template #icon>
                            <icon-park-outline-plus />
                          </template>
                        </n-button>
                      </template>
                      Thêm khách hàng
                    </n-tooltip>
                  </div>
                </div>
              </template>
              <n-space vertical :style="!customerId ? 'margin-top: 24px;' : ''">
                <div>
                  <div :class="!customerId ? 'text-sm text-gray-600 mb-1' : 'text-xs text-gray-500 mb-1'">Tên khách hàng
                  </div>
                  <n-input v-model:value="customerName" readonly placeholder="Nhập tên khách hàng" />
                </div>
                <div v-if="customerId">
                  <div class="text-xs text-gray-500 mb-1">Số điện thoại</div>
                  <n-input v-model:value="customerPhone" readonly placeholder="Nhập số điện thoại" />
                </div>
              </n-space>
            </n-card>

            <!-- Gợi ý Phiếu giảm giá -->
            <div
              v-if="phieuGiamGiaData && (phieuGiamGiaData.phieuGiamGiaThichHopResponse || (phieuGiamGiaData.phieuGiamGiaGoiYResponseList && phieuGiamGiaData.phieuGiamGiaGoiYResponseList.length > 0))"
              class="flex flex-col gap-3">

              <!-- Phiếu giảm giá tốt nhất đang áp dụng -->
              <div v-if="phieuGiamGiaData.phieuGiamGiaThichHopResponse"
                class="border border-orange-300 bg-orange-50 rounded-md p-3 relative overflow-hidden shadow-sm">
                <div
                  class="absolute right-0 top-0 bg-orange-500 text-white text-[10px] px-2 py-1 rounded-bl-md font-bold">
                  TỐT NHẤT
                </div>
                <div class="flex items-start gap-3">
                  <div class="mt-1">
                    <icon-park-outline-ticket class="text-orange-600 text-2xl" />
                  </div>
                  <div class="flex-1">
                    <div class="font-bold text-orange-700 mb-1 flex items-center gap-1 flex-wrap">
                      <span>[{{ phieuGiamGiaData.phieuGiamGiaThichHopResponse.maPhieuGiamGia }}] {{
                        phieuGiamGiaData.phieuGiamGiaThichHopResponse.tenPhieuGiamGia }}</span>
                      <span
                        class="bg-orange-100 border border-orange-200 text-orange-700 px-2 py-0.5 rounded text-xs">{{
                          phieuGiamGiaData.phieuGiamGiaThichHopResponse.doiTuongApDung === 'CA_NHAN' ? 'Cá nhân' : 'Công khai'
                        }}</span>
                    </div>
                    <div class="grid grid-cols-2 gap-x-2 gap-y-1 text-xs text-gray-700">
                      <div><span class="text-gray-500">Loại:</span> {{
                        phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia ===
                        'PHAN_TRAM' ? 'Phần trăm' : 'Tiền mặt' }}</div>
                      <div><span class="text-gray-500">Giảm:</span> <span class="font-bold text-red-600">{{
                        phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia === 'PHAN_TRAM' ?
                          phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiam + '%' :
                          fmt(phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiam) }}</span></div>
                      <div><span class="text-gray-500">Tối thiểu:</span> {{
                        fmt(phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiamToiThieu) }}</div>
                      <div v-if="phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia === 'PHAN_TRAM'"><span
                          class="text-gray-500">Tối đa:</span> {{
                            phieuGiamGiaData.phieuGiamGiaThichHopResponse.giamToiDa ?
                              fmt(phieuGiamGiaData.phieuGiamGiaThichHopResponse.giamToiDa) : 'Không giới hạn' }}</div>
                      <div
                        :class="phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia === 'PHAN_TRAM' ? 'col-span-2' : ''">
                        <span class="text-gray-500">HSD:</span> {{
                          phieuGiamGiaData.phieuGiamGiaThichHopResponse.thoiGianKetThuc ?
                            new Date(phieuGiamGiaData.phieuGiamGiaThichHopResponse.thoiGianKetThuc).toLocaleString('vi-VN')
                        : 'Không' }}
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Danh sách gợi ý mua thêm -->
              <div
                v-if="phieuGiamGiaData.phieuGiamGiaGoiYResponseList && phieuGiamGiaData.phieuGiamGiaGoiYResponseList.length > 0"
                class="border border-orange-200 bg-orange-50 rounded-md p-3 shadow-sm">
                <div class="font-semibold text-orange-700 text-sm mb-2 flex items-center gap-1">
                  <icon-park-outline-shopping-bag />
                  Gợi ý mua thêm để nhận ưu đãi
                </div>
                <n-scrollbar style="max-height: 250px;" class="pr-2">
                  <div class="flex flex-col gap-2">
                    <div v-for="pgg in phieuGiamGiaData.phieuGiamGiaGoiYResponseList" :key="pgg.id"
                      class="bg-white border border-orange-100 rounded p-2 text-xs relative overflow-hidden transition-all hover:border-orange-300">
                      <div class="font-bold text-orange-600 mb-1 flex items-center gap-1 flex-wrap">
                        <span>[{{ pgg.maPhieuGiamGia }}] {{ pgg.tenPhieuGiamGia }}</span>
                        <span
                          class="bg-orange-50 border border-orange-200 text-orange-600 px-2 py-0.5 rounded text-xs">{{
                            pgg.doiTuongApDung === 'CA_NHAN' ? 'Cá nhân' : 'Công khai' }}</span>
                      </div>
                      <div class="grid grid-cols-2 gap-x-2 gap-y-1 text-gray-600 mb-2">
                        <div><span class="text-gray-400">Loại:</span> {{ pgg.loaiGiamGia === 'PHAN_TRAM' ? 'Phần trăm' :
                          'Tiền mặt'
                          }}</div>
                        <div><span class="text-gray-400">Giảm:</span> <span class="text-red-500 font-semibold">{{
                          pgg.loaiGiamGia
                            === 'PHAN_TRAM' ? pgg.giaTriGiam + '%' : fmt(pgg.giaTriGiam) }}</span></div>
                        <div><span class="text-gray-400">Tối thiểu:</span> {{ fmt(pgg.giaTriGiamToiThieu) }}</div>
                        <div v-if="pgg.loaiGiamGia === 'PHAN_TRAM'"><span class="text-gray-400">Tối đa:</span> {{
                          pgg.giamToiDa ?
                          fmt(pgg.giamToiDa) : 'Không có' }}</div>
                        <div :class="pgg.loaiGiamGia === 'PHAN_TRAM' ? 'col-span-2' : ''"><span
                            class="text-gray-400">HSD:</span> {{
                              pgg.thoiGianKetThuc ? new Date(pgg.thoiGianKetThuc).toLocaleDateString('vi-VN') : 'Không' }}
                        </div>
                      </div>
                      <div
                        class="bg-orange-100 text-orange-800 p-1.5 rounded text-center border border-orange-200 font-medium">
                        Mua thêm: <span class="font-bold text-red-600">{{ fmt(pgg.goiYMuaThem) }}</span>
                      </div>
                    </div>
                  </div>
                </n-scrollbar>
              </div>
            </div>

            <!-- Thông tin đơn hàng -->
            <n-card size="small" :segmented="{ content: true, footer: 'soft' }">
              <template #header>
                <div class="flex justify-between items-center w-full">
                  <n-text class="font-bold text-lg text-black">Thông tin đơn hàng</n-text>
                  <div class="flex items-center gap-2 text-sm font-normal text-gray-600">
                    <span>{{ isDelivery ? 'Giao hàng' : 'Tại quầy' }}</span>
                    <n-switch class="shift-guard-mutate" v-model:value="isDelivery" size="small"
                      style="--n-rail-color-active: #A88148;" />
                  </div>
                </div>
              </template>

              <n-space vertical size="large">
                <div class="flex justify-between items-center mt-2">
                  <span class="text-gray-500">Tổng tiền hàng:</span>
                  <span class="font-bold">{{ fmt(tongTienHang) }}</span>
                </div>
                <div v-if="tienGiam > 0" class="flex justify-between items-center mt-2">
                  <span class="text-gray-500 flex items-center gap-2">
                    Giảm giá <span v-if="phieuGiamGiaData?.phieuGiamGiaThichHopResponse">{{
                      phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia === 'PHAN_TRAM' ?
                        phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiam + '%' :
                      fmt(phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiam) }}</span>
                    <span v-if="phieuGiamGiaData?.phieuGiamGiaThichHopResponse"
                      class="text-xs font-semibold px-2 py-0.5 rounded-full border"
                      style="background:#fff7ed; color:#A88148; border-color:#A88148;">
                      {{ phieuGiamGiaData.phieuGiamGiaThichHopResponse.maPhieuGiamGia }}
                    </span>
                  </span>
                  <span class="font-bold text-green-600">- {{ fmt(tienGiam) }}</span>
                </div>
                <div v-if="isDelivery" class="flex justify-between items-center mt-2">
                  <span class="text-gray-500 flex items-center gap-2">
                    Phí vận chuyển:
                    <img src="https://res.cloudinary.com/dkeb5f3nm/image/upload/v1780324701/pezqyuc7yttwgd7p2noj.png"
                      alt="GHN" class="h-8 object-contain" style="max-width: 80px;" />
                  </span>
                  <span v-if="tongTienHang >= 5000000" class="font-bold text-green-600 text-lg">Miễn phí</span>
                  <n-input v-else :value="phiVanChuyenRaw" @update:value="handlePhiVanChuyenUpdate"
                    placeholder="Phí ship" style="width: 120px">
                    <template #suffix>đ</template>
                  </n-input>
                </div>
                <div v-if="isDelivery && tongTienHang < 5000000"
                  class="text-sm text-orange-600 italic text-center mt-1 bg-orange-50 p-1.5 rounded border border-orange-100">
                  Mua thêm <span class="font-bold">{{ fmt(5000000 - tongTienHang) }}</span> để được miễn phí vận chuyển!
                </div>
                <div v-if="isDelivery && tongTienHang >= 5000000"
                  class="text-sm text-green-600 italic text-center mt-1 font-medium bg-green-50 p-1.5 rounded border border-green-100">
                  Đơn hàng của bạn đã được miễn phí vận chuyển!
                </div>

                <div class="border-t border-gray-200 mt-2 pt-2 flex justify-between items-center mb-4">
                  <span class="text-gray-600 font-bold">Tổng thanh toán:</span>
                  <n-text :style="`color:${PRIMARY}`" class="font-bold text-xl">{{ fmt(tongThanhToan) }}</n-text>
                </div>

                <div class="shift-guard-mutate">
                  <div class="text-xs text-gray-500 mb-2">Phương thức thanh toán:</div>
                  <div class="flex items-center gap-2 pb-2 w-full" style="flex-wrap: wrap;">
                    <n-button v-for="pt in filteredPtttList" :key="pt.id" :style="[
                      'border-radius: 6px; padding: 0 8px; height: 36px; white-space: nowrap; transition: all 0.3s ease; flex-shrink: 0;',
                      selectedPtttId === pt.id ? `border: 2px solid ${PRIMARY}; background-color: #FDF9F1; color: ${PRIMARY}; box-shadow: 0 0 5px rgba(168, 129, 72, 0.3);` : 'border: 1px solid #d1d5db; background-color: white;'
                    ]" @click="selectedPtttId = pt.id">
                      <template #icon>
                        <n-image v-if="pt.anhDaiDien" :src="pt.anhDaiDien" width="20" height="20" object-fit="contain"
                          preview-disabled />
                        <icon-park-outline-bank-card
                          v-else-if="pt.tenPhuongThuc?.toLowerCase().includes('tiền mặt & ck') || pt.tenPhuongThuc?.toLowerCase().includes('tiền mặt và chuyển khoản') || pt.tenPhuongThuc?.toLowerCase().includes('chuyển khoản')"
                          style="font-size: 18px;" />
                        <icon-park-outline-wallet v-else style="font-size: 18px;" />
                      </template>
                      <span :style="selectedPtttId === pt.id ? 'font-weight: 600;' : ''">{{ pt.tenPhuongThuc }}</span>
                    </n-button>
                  </div>

                  <div v-if="isTienMatSelected"
                    class="mt-4 flex flex-col gap-3 p-3 bg-gray-50 rounded-lg border border-gray-200">
                    <div class="flex items-center justify-between">
                      <span class="text-sm text-gray-600">{{ isCaHai ? 'Tiền mặt khách đưa:' : 'Tiền khách đưa:'
                        }}</span>
                      <n-input :value="tienKhachDuaRaw" @update:value="handleTienKhachDuaUpdate"
                        placeholder="Nhập số tiền" style="width: 150px">
                        <template #suffix>đ</template>
                      </n-input>
                    </div>
                    <div class="flex items-center justify-between">
                      <span class="text-sm text-gray-600">
                        {{ isCaHai ? 'Cần chuyển khoản:' : (tienThua >= 0 ? 'Tiền thừa:' : 'Tiền thiếu:') }}
                      </span>
                      <span
                        :class="isCaHai ? 'font-bold text-blue-600' : (tienThua >= 0 ? 'font-bold text-green-600' : 'font-bold text-red-500')">
                        {{ isCaHai ? fmt(Math.abs(tienThua)) : (tienThua >= 0 ? fmt(tienThua) : fmt(Math.abs(tienThua)))
                        }}
                      </span>
                    </div>
                  </div>
                </div>

                <div class="mt-6">
                  <n-button class="shift-guard-mutate" block size="large" :disabled="isXacNhanDisabled || loading"
                    :style="isXacNhanDisabled || loading
                      ? 'background-color: #e5e7eb; border: none; color: #9ca3af; border-radius: 6px; font-weight: bold; height: 50px; font-size: 16px; cursor: not-allowed;'
                      : 'background-color: #A88148; border: none; color: white; border-radius: 6px; font-weight: bold; height: 50px; font-size: 16px; cursor: pointer;'"
                    @click="handleXacNhanThanhToan">
                    {{ isCalculatingFee ? 'Đang tính phí vận chuyển...' : (isCOD ? 'Xác nhận đặt hàng' : 'Xác nhận thanh toán') }}
                  </n-button>
                </div>
              </n-space>
            </n-card>
          </n-space>
        </div>
      </div>
    </div>
    <EditRecipientModal v-model:show="showEditRecipientModal" :hoa-don-id="activeHoaDonId"
      @saved="handleSaveRecipient" />
    <QrScannerModal ref="qrScannerRef" @scan="handleScanProduct" />
    <SePayModal v-model:show="showSePayModal" :amount="tongThanhToan" :order-code="activeHoaDon?.maHoaDon || ''"
      :is-paid="isSePayPaid" @confirm-payment="handleVNPayConfirm" />
  </div>
</template>

<style scoped></style>

<style>
body.hide-back-top .n-back-top {
  display: none !important;
}
</style>
