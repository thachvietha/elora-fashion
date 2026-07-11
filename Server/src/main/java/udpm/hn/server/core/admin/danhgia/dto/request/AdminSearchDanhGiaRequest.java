package udpm.hn.server.core.admin.danhgia.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminSearchDanhGiaRequest {
  private String keyword; // Tìm theo tên sản phẩm, tên khách hàng
  private String trangThai; // "HIEN_THI" | "AN" | "CHO_DUYET"
  private String aiKetQua; // "OK" | "BAD" | "SPAM"
  private String sanPhamId; // Filter theo sản phẩm
  private Integer soSao; // Filter theo số sao (1-5)
  private int page = 0;
  private int size = 10;
}
