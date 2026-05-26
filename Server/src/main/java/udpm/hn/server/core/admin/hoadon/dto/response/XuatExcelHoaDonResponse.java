package udpm.hn.server.core.admin.hoadon.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

import java.math.BigDecimal;

public interface XuatExcelHoaDonResponse  {

    Integer getOrderNumber();

    String getMaHoaDon();

    String getHoVaTen();

    String getHoVaTenKhachHang();

    String getSoDienThoaiKhachHang();


    String getLoaiHoaDon();


    BigDecimal getTongTienSauGiam();

    String getTrangThaiHoaDon();

    Long getNgayTao();
}
