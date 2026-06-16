package udpm.hn.server.core.admin.banhang.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

import udpm.hn.server.infrastructure.constant.EntityStatus;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DanhSachSanPhamGioHangResponse {
    Long orderNumber;
    String id;
    String duongDanAnh;
    String maSanPhamChiTiet;
    String tenSanPham;
    String tenMauSac;
    String tenKichCo;
    BigDecimal donGia;
    Long soLuong;
    BigDecimal thanhTien;
    Long soLuongKho;
    BigDecimal giaBan;
    BigDecimal giaBanTruocGiam;
    Double giaTriGiamGia;
    Long ngayTao;


}
