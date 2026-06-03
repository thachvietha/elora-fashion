import { API_VNPAY } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
  ResponseList,
  PaginationParams,
  DefaultResponse,
  DataCombobox,
} from '@/typings/api/api.common'
import request from '@/service/request'

export interface CreatePaymentRequest {
  amount: number
  orderInfo: string
  txnRef: string
  bankCode?: string
  language?: string
}

export interface CreatePaymentResponse {
  code: string
  message: string
  paymentUrl: string
  txnRef: string
}

export const createPayment = (
  data: CreatePaymentRequest
): Promise<AxiosResponse<CreatePaymentResponse>> => {
  return request.post(`${API_VNPAY}/create-payment`, data)
}

// ============================================================
// 2. Query giao dịch
// ============================================================
export interface QueryTransactionRequest {
  txnRef: string
  transDate: string
  orderInfo?: string
}

export const queryTransaction = (data: QueryTransactionRequest): Promise<AxiosResponse<any>> => {
  return request.post(`${API_VNPAY}/query`, data)
}

// ============================================================
// 3. Hoàn tiền
// ============================================================
export interface RefundRequest {
  txnRef: string
  amount: number
  transactionType?: '02' | '03' // 02: hoàn toàn, 03: hoàn một phần
  transDate: string
  user?: string
  orderInfo?: string
}

export const refundTransaction = (data: RefundRequest): Promise<AxiosResponse<any>> => {
  return request.post(`${API_VNPAY}/refund`, data)
}
