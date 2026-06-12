package udpm.hn.server.core.admin.thongke.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TopProductDTO {
    private String tenSanPham;
    private Long daBan;
    private String tongDoanhThu;
}