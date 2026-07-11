package udpm.hn.server.core.customer.dto.request;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerSuaSanPhamDonHangRequest {

  private List<Item> items;

  @Getter
  @Setter
  public static class Item {
    private String hoaDonChiTietId;
    private Long soLuongMoi; // 0 = xóa dòng này
  }
}
