package udpm.hn.server.core.customer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DotGiamGiaHomepageResponse {
    private String id;
    private String maDotGiamGia;
    private String tenDotGiamGia;
    private BigDecimal giaTriGiamGia;
    private LocalDateTime ngayBatDau;
    private LocalDateTime ngayKetThuc;
    private String moTa;
    private Integer soLuongSanPham;
    private String duongDanAnh;
}
