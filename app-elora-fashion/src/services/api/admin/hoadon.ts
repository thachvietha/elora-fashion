import request from '../../request';
import { API_ADMIN_HOA_DON } from '../../../constants/url';
import { DataCombobox, DefaultResponse } from '../../../typings/api/api.common';

export async function getAllMauSacCombobox() {
  try {
    const res = await request.get<DefaultResponse<DataCombobox[]>>(
      `${API_ADMIN_HOA_DON}/mau-sac-combobox`
    );
    return res.data.data || [];
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách combobox màu sắc');
  }
}

export async function getAllKichCoCombobox() {
  try {
    const res = await request.get<DefaultResponse<DataCombobox[]>>(
      `${API_ADMIN_HOA_DON}/kich-co-combobox`
    );
    return res.data.data || [];
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách combobox kích cỡ');
  }
}
