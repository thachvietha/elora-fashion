package udpm.hn.server.core.admin.thongke.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TopSanPhamDTO {
    private String ten;
    private String sku;
    private long soLuong;
    private long doanhThu;
}