package udpm.hn.server.core.admin.banhang.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityDoiTuongApDung;
import udpm.hn.server.infrastructure.constant.EntityLoaiGiamGia;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;

import java.math.BigDecimal;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ThanhToanHoaDonRequest {
    String phuongThucThanhToanId;
    BigDecimal phiVanChuyen;
    String phieuGiamGiaId;
    BigDecimal soTienGiamGia;
     BigDecimal giaTriGiam;
     BigDecimal giamToiDa;
     BigDecimal giaTriGiamToiThieu;
     EntityLoaiGiamGia loaiGiamGia;
    EntityDoiTuongApDung doiTuongApDung;
    EntityLoaiHoaDon loaiHoaDon;
    BigDecimal tienMat;
    BigDecimal tienCk;
    Boolean caHai;

    String maTinhThanh;
    String maPhuongXa;
    String diaChiChiTiet;

    BigDecimal tongTienHangFrontend;
}
