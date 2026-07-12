/**
 * Shared upload utilities
 */
import { API_CLOUD_UPLOAD } from '@/constants/url'
import request from '@/service/request'

/**
 * Upload single image to Cloudinary
 * @param file - Image file to upload
 * @returns URL of uploaded image
 */
export async function uploadImage(file: File): Promise<string> {
  try {
    const formData = new FormData()
    formData.append('file', file)

    const res = await request({
      url: API_CLOUD_UPLOAD,
      method: 'POST',
      data: formData,
    })

    return res.data.url
  } catch (error: any) {
    throw new Error(error.response?.data?.message || error.response?.data || 'Không thể upload ảnh')
  }
}

/**
 * Upload multiple images to Cloudinary
 * @param files - Array of image files
 * @returns Array of uploaded image URLs
 */
export async function uploadImages(files: File[]): Promise<string[]> {
  const uploadPromises = files.map(file => uploadImage(file))
  return Promise.all(uploadPromises)
}

/**
 * Validate image file before upload
 * @param file - File to validate
 * @param maxSize - Max size in bytes (default 5MB)
 */
export function validateImageFile(file: File, maxSize = 5 * 1024 * 1024): void {
  if (!file.type.startsWith('image/')) {
    throw new Error(`File ${file.name} không phải ảnh`)
  }
  
  if (file.size > maxSize) {
    const sizeMB = Math.round(maxSize / 1024 / 1024)
    throw new Error(`File ${file.name} quá lớn (tối đa ${sizeMB}MB)`)
  }
}
