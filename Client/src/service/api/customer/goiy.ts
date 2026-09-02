import { API_PUBLIC_GOI_Y, API_PUBLIC_GOI_Y_QUESTIONS } from '@/constants/url'
import request from '@/service/request'

export interface GoiYRequest {
  answers?: Record<string, string>
  imageBase64?: string
}

export interface GoiYQuestion {
  key: string
  question: string
  options: string[]
}

export interface SanPhamGoiY {
  id: string
  maSanPham: string
  tenSanPham: string
  minGiaBan: number | null
  maxGiaBan: number | null
  hinhAnh: string | null
  diemTrungBinh: number
  soLuongDanhGia: number
  tenThuongHieu: string | null
  tenChatLieu: string | null
}

export interface GoiYResponse {
  explanation: string
  products: SanPhamGoiY[]
  /** KHOP_DU = khớp mọi tiêu chí; GAN_DUNG = chỉ khớp ngân sách; THAM_KHAO = không khớp gì */
  mucDoKhop?: 'KHOP_DU' | 'GAN_DUNG' | 'THAM_KHAO'
}

async function goiYRequest(data: GoiYRequest): Promise<{
  data: GoiYResponse | null
  message: string
}> {
  try {
    const res = await request({
      url: API_PUBLIC_GOI_Y,
      method: 'POST',
      data,
      timeout: 150000,
    })
    return { data: (res as any).data?.data || null, message: (res as any).data?.message || '' }
  } catch (error: any) {
    if (error.code === 'ECONNABORTED') {
      throw new Error('Yêu cầu quá thời gian, vui lòng thử lại với ảnh nhỏ hơn')
    }
    throw new Error(error.response?.data?.message || 'Lỗi kết nối đến máy chủ')
  }
}

export async function goiY(answers: Record<string, string>): Promise<{
  data: GoiYResponse | null
  message: string
}> {
  return goiYRequest({ answers })
}

export async function getGoiYQuestions(): Promise<GoiYQuestion[]> {
  try {
    const res: any = await request({
      url: API_PUBLIC_GOI_Y_QUESTIONS,
      method: 'GET',
    })
    return (res as any).data?.data || []
  } catch {
    return []
  }
}

export async function goiYWithImage(file: File): Promise<{
  data: GoiYResponse | null
  message: string
}> {
  const compressed = await compressImage(file)
  const base64 = await fileToBase64(compressed)
  return goiYRequest({ imageBase64: base64 })
}

function fileToBase64(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result as string)
    reader.onerror = () => reject(new Error('Không thể đọc file ảnh'))
    reader.readAsDataURL(file)
  })
}

async function compressImage(file: File, maxDimension = 1200, quality = 0.8): Promise<File> {
  const img = await createImageBitmap(file)
  let { width, height } = img
  if (width > maxDimension || height > maxDimension) {
    const ratio = Math.min(maxDimension / width, maxDimension / height)
    width = Math.round(width * ratio)
    height = Math.round(height * ratio)
  }
  const canvas = document.createElement('canvas')
  canvas.width = width
  canvas.height = height
  const ctx = canvas.getContext('2d')!
  ctx.drawImage(img, 0, 0, width, height)
  img.close()
  return new Promise((resolve) => {
    canvas.toBlob((blob) => {
      if (blob) resolve(new File([blob], file.name, { type: file.type }))
      else resolve(file)
    }, file.type, quality)
  })
}

export function validateImageFile(file: File): string | null {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/webp']
  if (!allowedTypes.includes(file.type)) {
    return 'Chỉ chấp nhận file ảnh JPG, PNG hoặc WEBP'
  }
  const maxSize = 5 * 1024 * 1024
  if (file.size > maxSize) {
    return 'Ảnh quá lớn (tối đa 5MB)'
  }
  return null
}
