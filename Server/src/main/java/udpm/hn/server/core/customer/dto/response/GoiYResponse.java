package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoiYResponse {

  String explanation;
  List<SanPhamGoiY> products;

  @Getter
  @Setter
  @FieldDefaults(level = AccessLevel.PRIVATE)
  public static class SanPhamGoiY {
    String id;
    String maSanPham;
    String tenSanPham;
    BigDecimal minGiaBan;
    BigDecimal maxGiaBan;
    String hinhAnh;
    Double diemTrungBinh;
    Integer soLuongDanhGia;
    String tenThuongHieu;
    String tenChatLieu;
  }

}
