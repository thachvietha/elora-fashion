package udpm.hn.server.core.admin.danhgia.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDanhGiaAiResponse {
  private String id;
  private String phienChatId;
  private String khachHangId;
  private String tenKhachHang;
  private String emailKhachHang;
  private Integer soSao;
  private String nhanXet;
  private Long ngayDanhGia;
  private Long thoiGianBatDau;
  private Long thoiGianKetThuc;
}
