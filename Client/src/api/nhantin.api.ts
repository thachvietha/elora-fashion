import request from '@/service/request'
import { VITE_BASE_URL_CLIENT_SOCKET } from '@/constants/url'
import { onUnmounted, ref, type Ref } from 'vue'
import { Client } from '@stomp/stompjs'
// eslint-disable-next-line ts/ban-ts-comment
// @ts-expect-error
import SockJS from 'sockjs-client/dist/sockjs.min.js'
import { local } from '@/utils/storage'

// ===================== API BASE =====================
const PREFIX_NHAN_TIN = '/api/v1/common/nhan-tin'

// ===================== TYPES =====================
export interface SendMessageRequest {
  phienChatId: string
  nguoiGuiId: string
  noiDung: string
  anhUrls?: string[]
}

export interface TaoPhienChatRequest {
  khachHangId?: string
  tenKhachHang?: string
  anhKhachHang?: string
  loaiPhienChat?: 'NHAN_VIEN' | 'AI'
}

export interface NhanPhienChatRequest {
  phienChatId: string
  nhanVienId: string
}

export interface MarkAsReadRequest {
  phienChatId: string
  nguoiDocId: string
}

export interface TinNhanResponse {
  id: string
  nguoiGuiId: string
  loaiNguoiGui: 'NHAN_VIEN' | 'KHACH_HANG' | 'AI' | 'SYSTEM'
  noiDung: string
  thoiGianGui: number
  trangThai: 'DA_GUI' | 'DA_NHAN' | 'DA_XEM' | 'THAT_BAI'
  anhUrls?: string[]
}

export interface PhienChatResponse {
  id: string
  tenKhachHang: string
  anhKhachHang: string | null
  lanCuoiHoatDong: number
  soTinNhanChuaDoc: number
  loaiPhienChat?: 'NHAN_VIEN' | 'AI'
}

// ===================== API CALLS =====================

/** Gửi tin nhắn */
export const sendMessage = (data: SendMessageRequest) =>
  request.post(`${PREFIX_NHAN_TIN}/send`, data)

/** Lấy tin nhắn theo phiên chat */
export const getMessagesByPhienChat = (phienChatId: string) =>
  request.get(`${PREFIX_NHAN_TIN}/phien-chat/${phienChatId}`)

/** Nhân viên nhận phiên chat */
export const nhanPhienChat = (data: NhanPhienChatRequest) =>
  request.post(`${PREFIX_NHAN_TIN}/nhan-phien-chat`, data)

/** Lấy danh sách phiên chat của nhân viên */
export const getPhienChatForNhanVien = (nhanVienId: string) =>
  request.get(`${PREFIX_NHAN_TIN}/phien-chat/nhan-vien/${nhanVienId}`)

/** Lấy danh sách phiên chat đã đóng của nhân viên */
export const getClosedPhienChatForNhanVien = (nhanVienId: string) =>
  request.get(`${PREFIX_NHAN_TIN}/phien-chat/nhan-vien/${nhanVienId}/closed`)

/** Đánh dấu đã đọc */
export const markAsRead = (data: MarkAsReadRequest) =>
  request.post(`${PREFIX_NHAN_TIN}/mark-as-read`, data)

/** Tạo phiên chat mới (cho khách hàng) */
export const taoPhienChat = (data: TaoPhienChatRequest) =>
  request.post(`${PREFIX_NHAN_TIN}/tao-phien-chat`, data)

/** Lấy phiên chat theo khách hàng ID */
export const getPhienChatByKhachHang = (khachHangId: string) =>
  request.get(`${PREFIX_NHAN_TIN}/phien-chat/khach-hang/${khachHangId}`)

/** Lấy danh sách phiên chat đã đóng của khách hàng */
export const getClosedPhienChatByKhachHang = (khachHangId: string) =>
  request.get(`${PREFIX_NHAN_TIN}/phien-chat/khach-hang/${khachHangId}/closed`)

/** Lấy chi tiết phiên chat theo ID */
export const getPhienChatDetail = (phienChatId: string) =>
  request.get(`${PREFIX_NHAN_TIN}/phien-chat/detail/${phienChatId}`)

/** Chuyển cuộc trò chuyện từ AI sang Nhân viên */
export function chuyenSangNhanVien(phienChatId: string) {
  return request({
    url: `${PREFIX_NHAN_TIN}/chuyen-nhan-vien/${phienChatId}`,
    method: 'post'
  })
}

export function ketThucPhienChat(phienChatId: string) {
  return request({
    url: `${PREFIX_NHAN_TIN}/ket-thuc/${phienChatId}`,
    method: 'post'
  })
}

export function danhGiaPhienChat(data: { phienChatId: string; diemDanhGia: number; nhanXet: string }) {
  return request({
    url: `${PREFIX_NHAN_TIN}/danh-gia`,
    method: 'post',
    data
  })
}

export function boQuaDanhGiaPhienChat(phienChatId: string) {
  return request({
    url: `${PREFIX_NHAN_TIN}/bo-qua-danh-gia/${phienChatId}`,
    method: 'post'
  })
}

/** Lấy phiên chat AI theo khách hàng ID */
export const getPhienChatAiByKhachHang = (khachHangId: string) =>
  request.get(`${PREFIX_NHAN_TIN}/ai/phien-chat/khach-hang/${khachHangId}`)

/** Lấy phiên chat AI theo nhân viên ID */
export const getPhienChatAiByNhanVien = (nhanVienId: string) =>
  request.get(`${PREFIX_NHAN_TIN}/ai/phien-chat/nhan-vien/${nhanVienId}`)

/** Tạo phiên chat AI mới */
export const taoPhienChatAi = (data: TaoPhienChatRequest) =>
  request.post(`${PREFIX_NHAN_TIN}/ai/tao-phien-chat`, data)

/** Lấy tin nhắn theo phiên chat AI */
export const getMessagesByPhienChatAi = (phienChatAiId: string) =>
  request.get(`${PREFIX_NHAN_TIN}/ai/phien-chat/${phienChatAiId}`)

/** Gửi tin nhắn AI */
export const sendAiMessage = (data: SendMessageRequest) =>
  request.post(`${PREFIX_NHAN_TIN}/ai/send`, data)

/** Lấy danh sách phiên chat chưa nhận (cho nhân viên) */
export const getDanhSachPhienChatChuaNhan = () =>
  request.get(`${PREFIX_NHAN_TIN}/phien-chat/chua-nhan`)

/** Lấy danh sách phiên chat chưa nhận từ nhân viên (cho nhân viên) */
export const getDanhSachPhienChatChuaNhanTuNhanVien = () =>
  request.get(`${PREFIX_NHAN_TIN}/phien-chat/chua-nhan/nhan-vien`)

/** Upload ảnh lên Cloudinary qua server, trả về URL */
export const uploadAnhChat = async (file: File): Promise<string> => {
  const formData = new FormData()
  formData.append('file', file)
  const res = await request.post(`${PREFIX_NHAN_TIN}/upload-anh`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  } as any)
  const data = (res as any).data
  if (data?.success && data?.data?.url) return data.data.url
  throw new Error('Upload ảnh thất bại')
}

// ===================== WEBSOCKET =====================
const WS_URL = `${VITE_BASE_URL_CLIENT_SOCKET}/ws`

export function useChatSocket(
  phienChatId: Ref<string | null>,
  onMessage: (msg: TinNhanResponse) => void,
  onStatusMessage?: (msg: any) => void
) {
  const connected = ref(false)
  let subscription: any = null
  let statusSubscription: any = null

  const client = new Client({
    webSocketFactory: () => new (SockJS as any)(WS_URL),
    reconnectDelay: 5000,
    heartbeatIncoming: 4000,
    heartbeatOutgoing: 4000,
    connectHeaders: {
      Authorization: `Bearer ${local.get('accessToken') ?? ''}`,
    },
    onConnect: () => {
      connected.value = true
      subscribeTopic()
    },
    onDisconnect: () => {
      connected.value = false
    },
    onStompError: (frame) => console.error('STOMP error', frame.headers['message']),
  })

  function subscribeTopic() {
    if (subscription) {
      subscription.unsubscribe()
      subscription = null
    }
    if (statusSubscription) {
      statusSubscription.unsubscribe()
      statusSubscription = null
    }
    if (phienChatId.value && client.connected) {
      const topicPath = `/topic/phien-chat/${phienChatId.value}`
      subscription = client.subscribe(topicPath, (msg) => {
        try {
          const data: TinNhanResponse = JSON.parse(msg.body)
          onMessage(data)
        } catch (e) {
          console.error('WS parse error', e)
        }
      })
      if (onStatusMessage) {
        statusSubscription = client.subscribe(`${topicPath}/status`, (msg) => {
          try {
            const data = JSON.parse(msg.body)
            onStatusMessage(data)
          } catch (e) {
            console.error('WS status parse error', e)
          }
        })
      }
    }
  }

  function sendViaSocket(request: SendMessageRequest) {
    if (client.connected) {
      client.publish({
        destination: '/app/chat.sendMessage',
        body: JSON.stringify(request),
      })
    }
  }

  function changePhienChat(newId: string | null, isAiMode: boolean = false) {
    void isAiMode
    phienChatId.value = newId
    subscribeTopic()
  }

  client.activate()
  onUnmounted(() => client.deactivate())

  return { connected, sendViaSocket, changePhienChat }
}
