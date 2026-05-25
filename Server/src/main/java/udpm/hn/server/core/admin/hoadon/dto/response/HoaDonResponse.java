package udpm.hn.server.core.admin.hoadon.dto.response;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import udpm.hn.server.core.common.base.IsIdentify;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface HoaDonResponse extends IsIdentify {

    Integer getOrderNumber();
    String getMaHoaDon();

    String getTenNhanVien();

    String getHoVaTenKhachHang();

    String getSoDienThoaiKhachHang();


    String getLoaiHoaDon();


    BigDecimal getTongTienSauGiam();

    BigDecimal getTrangThaiHoaDon();
Long getNgayTao();
}
