import request from '../../request'

// SEARCH
export const searchDotGiamGia = (params: any) => {
  return request.get('/api/v1/admin/dot-giam-gia/getAll', { params })
}

// DETAIL
export const getDetailDotGiamGia = (id: string) => {
  return request.get('/api/v1/admin/dot-giam-gia/detail', { params: { id } })
}

// CREATE
export const createDotGiamGia = (data: any) => {
  return request.post('/api/v1/admin/dot-giam-gia', data)
}

// UPDATE
export const updateDotGiamGia = (data: any) => {
  return request.post('/api/v1/admin/dot-giam-gia/cap-nhat', data)
}

// DELETE (Soft delete)
export const deleteDotGiamGia = (id: string) => {
  return request.post('/api/v1/admin/dot-giam-gia/xoa', { id })
}

// CHANGE STATUS
export const changeStatusDotGiamGia = (id: string, status: 'ACTIVE' | 'INACTIVE') => {
  return request.put(`/api/v1/admin/dot-giam-gia/change-status/${id}`, null, {
    params: { status }
  })
}

// ADD DETAIL
export const addChiTietDotGiamGia = (data: any) => {
  return request.post('/api/v1/admin/dot-giam-gia/chi-tiet', data)
}

// UPDATE DETAIL
export const updateChiTietDotGiamGia = (data: any) => {
  return request.post('/api/v1/admin/dot-giam-gia/chi-tiet/cap-nhat', data)
}

// DELETE DETAIL
export const deleteChiTietDotGiamGia = (chiTietDotGiamGiaId: string) => {
  return request.post('/api/v1/admin/dot-giam-gia/chi-tiet/xoa', { chiTietDotGiamGiaId })
}

// GET ALL ACTIVE PRODUCT DETAILS
export const getSanPhamChiTietList = () => {
  return request.get('/api/v1/admin/dot-giam-gia/san-pham-chi-tiet')
}

// GET SAN PHAM LIST
export const getSanPhamList = (params: any) => {
  return request.get('/api/v1/admin/dot-giam-gia/san-pham', { params })
}

// SEARCH SAN PHAM CHI TIET
export const searchSanPhamChiTietDotGiamGia = (data: any) => {
  return request.post('/api/v1/admin/dot-giam-gia/san-pham-chi-tiet/search', data)
}

// GET DANH SACH MAU SAC
export const getDanhSachMauSac = () => {
  return request.get('/api/v1/admin/dot-giam-gia/mau-sac')
}

// GET DANH SACH KICH CO
export const getDanhSachKichCo = () => {
  return request.get('/api/v1/admin/dot-giam-gia/kich-co')
}
