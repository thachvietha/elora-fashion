-- ============================================
-- SCRIPT DỌN DỮ LIỆU SAI TRONG BẢNG chi_tiet_dot_giam_gia
-- ============================================
-- Vấn đề: Cột san_pham_chi_tiet_id chứa giá trị sai (VD: "KICH_CO_L", "KICH_CO_M") 
-- thay vì UUID hợp lệ của sản phẩm chi tiết
-- 
-- Giải pháp: Xóa tất cả dữ liệu sai và tạo lại các đợt giảm giá qua giao diện
-- ============================================

-- BƯỚC 1: Kiểm tra dữ liệu sai (không bắt buộc, chỉ để xem)
SELECT 
    ctdgg.id,
    ctdgg.san_pham_chi_tiet_id,
    dgg.ten_dot_giam_gia,
    dgg.ngay_bat_dau,
    dgg.ngay_ket_thuc
FROM chi_tiet_dot_giam_gia ctdgg
LEFT JOIN dot_giam_gia dgg ON ctdgg.dot_giam_gia_id = dgg.id
LEFT JOIN san_pham_chi_tiet spct ON ctdgg.san_pham_chi_tiet_id = spct.id
WHERE spct.id IS NULL;  -- Các bản ghi có san_pham_chi_tiet_id không tồn tại

-- BƯỚC 2: Xóa tất cả dữ liệu sai trong bảng chi_tiet_dot_giam_gia
-- CẢNH BÁO: Lệnh này sẽ xóa tất cả chi tiết đợt giảm giá có san_pham_chi_tiet_id không hợp lệ
DELETE FROM chi_tiet_dot_giam_gia 
WHERE san_pham_chi_tiet_id NOT IN (
    SELECT id FROM san_pham_chi_tiet
);

-- HOẶC: Nếu muốn xóa tất cả chi tiết đợt giảm giá để bắt đầu lại từ đầu
-- Uncomment 2 dòng bên dưới nếu muốn xóa toàn bộ
-- TRUNCATE TABLE chi_tiet_dot_giam_gia;
-- ALTER TABLE chi_tiet_dot_giam_gia AUTO_INCREMENT = 1;

-- BƯỚC 3: (Tùy chọn) Nếu muốn xóa luôn các đợt giảm giá không có sản phẩm nào
DELETE FROM dot_giam_gia 
WHERE id NOT IN (
    SELECT DISTINCT dot_giam_gia_id 
    FROM chi_tiet_dot_giam_gia
);

-- BƯỚC 4: Kiểm tra lại sau khi dọn dẹp
SELECT 
    COUNT(*) as tong_chi_tiet_dot_giam_gia,
    COUNT(DISTINCT dot_giam_gia_id) as so_dot_giam_gia_con_lai
FROM chi_tiet_dot_giam_gia;

-- ============================================
-- SAU KHI CHẠY SCRIPT NÀY:
-- 1. Khởi động lại Spring Boot server
-- 2. Vào giao diện quản lý đợt giảm giá
-- 3. Tạo lại các đợt giảm giá bằng cách chọn sản phẩm chi tiết từ danh sách
-- 4. Kiểm tra lại màn hình sản phẩm/biến thể xem đã hiện discount chưa
-- ============================================
