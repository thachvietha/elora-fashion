package udpm.hn.server.core.admin.banhang.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

import java.math.BigDecimal;

public interface ChonSanPhamResponse extends IsIdentify {
    Long getOrderNumber();

    String getMaSanPhamChiTiet();
    String getDuongDanAnh();

    String getTenSanPham();

    String getTenMauSac();

    String getTenKichCo();

    Integer getSoLuong();

    BigDecimal getGiaBan();
    BigDecimal getMaxGiaBan();
    BigDecimal getGiaTriGiamGia();
    BigDecimal getGiaBanTrcGiam();
    BigDecimal getGiaBanSauGiam();
}
