package udpm.hn.server.core.customer.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerSuaThongTinGiaoHangRequest {
    private String hoVaTen;
    private String soDienThoai;
    private String diaChi;
    private String ghiChu;
}
