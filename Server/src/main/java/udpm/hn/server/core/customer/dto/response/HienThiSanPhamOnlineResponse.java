package udpm.hn.server.core.customer.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

import java.math.BigDecimal;

public interface HienThiSanPhamOnlineResponse  extends IsIdentify {
    Long getOrderNumber();
    Long getTongDaBan();

    String getMaSanPham();
    String getDuongDanAnh();

    String getTenSanPham();



    Integer getSoLuong();
    String getTrangThai();
    BigDecimal getGiaTriGiamGia();
    BigDecimal getMinGiaBan();
    BigDecimal getMaxGiaBan();

    BigDecimal getMinGiaBanSauGiam();
    BigDecimal getMaxGiaBanSauGiam();
}
