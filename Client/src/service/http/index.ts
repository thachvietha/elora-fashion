import { createAlovaInstance } from './alova'
import { API_URL } from '@/constants/url'

export const request = createAlovaInstance({
  baseURL: API_URL,
})

export const blankInstance = createAlovaInstance({
  baseURL: '',
})
