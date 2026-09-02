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

  /**
   * Kết quả khớp quiz đến đâu: KHOP_DU = khớp mọi tiêu chí; GAN_DUNG = phải bỏ bớt thuộc tính,
   * chỉ còn giữ đúng tầm ngân sách; THAM_KHAO = không món nào khớp kể cả ngân sách, danh sách
   * chỉ là hàng nổi bật của cửa hàng. FE dựa vào đây để hiện băng thông báo trung thực.
   */
  String mucDoKhop;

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
