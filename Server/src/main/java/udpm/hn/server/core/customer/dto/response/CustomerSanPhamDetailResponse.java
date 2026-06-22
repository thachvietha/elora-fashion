package udpm.hn.server.core.customer.dto.response;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CustomerSanPhamDetailResponse {
    private String id;
    private String maSanPham;
    private String tenSanPham;
    private String moTa;
    private String tenThuongHieu;
    private String tenXuatXu;
    private String tenPhongCach;
    private String tenChatLieu;
    private String tenCoAo;
    private String tenTayAo;
    private List<SanPhamChiTietDto> bienTheList;
    private List<String> listHinhAnh;

    @Getter
    @Setter
    public static class SanPhamChiTietDto {
        private String id;
        private String maSanPhamChiTiet;
        private Long soLuong;
        private BigDecimal giaBan;
        private BigDecimal giaBanSauGiam;
        private String mauSacId;
        private String tenMauSac;
        private String maMauHex;
        private String kichCoId;
        private String tenKichCo;
    }
}
