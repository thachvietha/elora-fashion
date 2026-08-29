package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Kết quả tính toán lại đơn hàng ngay trước khi đặt, dùng để đối chiếu với những gì khách đang nhìn
 * thấy trên màn thanh toán. Được tính bằng đúng logic mà {@code checkout()} sử dụng nên số tiền ở
 * đây chính là số tiền khách sẽ thực trả.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCheckoutPreviewResponse {

  private List<Item> items;

  /** Tổng tiền hàng trước khi trừ phiếu giảm giá. */
  private BigDecimal tongTienTruocGiam;

  /** Số tiền phiếu giảm giá thực sự trừ được (0 nếu không áp dụng được). */
  private BigDecimal tienGiamVoucher;

  /** Tổng tiền hàng sau khi trừ phiếu giảm giá, chưa gồm phí vận chuyển. */
  private BigDecimal tongTienSauGiam;

  /** true nếu phiếu giảm giá đang chọn vẫn dùng được tại thời điểm này. */
  private boolean voucherHopLe;

  /** Mã phiếu giảm giá đang chọn, để cảnh báo nói rõ phiếu nào. */
  private String maPhieuGiamGia;

  /** Mô tả cách phiếu giảm giá tính tiền, ví dụ "giảm 10% tổng tiền hàng, tối đa 50.000đ". */
  private String moTaGiamGia;

  /** Lý do phiếu giảm giá không dùng được, null nếu vẫn hợp lệ hoặc không chọn phiếu nào. */
  private String voucherLyDo;

  /** Lỗi khiến đơn hàng không thể đặt được (hết hàng, ngừng kinh doanh...), null nếu đặt được. */
  private String loiChanDon;

  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Item {
    private String productDetailId;
    private String tenSanPham;
    private String mauSac;
    private String kichCo;

    /** Số lượng khách đang đặt. */
    private Long soLuong;

    /** Tồn kho hiện tại của biến thể. */
    private Long soLuongTonKho;

    /** Đơn giá thực tế sẽ được tính (đã áp dụng đợt giảm giá đang diễn ra nếu có). */
    private BigDecimal donGia;

    /** Giá gốc chưa giảm, để hiển thị đối chiếu. */
    private BigDecimal giaBanGoc;

    /**
     * Tên các đợt giảm giá đang áp cho biến thể tại thời điểm kiểm tra. Rỗng nghĩa là biến thể
     * đang bán theo giá gốc, dùng để cảnh báo nói rõ giá đổi vì đợt giảm giá nào.
     */
    private List<String> dotGiamGiaDangApDung;

    private BigDecimal thanhTien;

    /** false nếu sản phẩm/biến thể đã bị ngừng kinh doanh. */
    private boolean conKinhDoanh;

    /** false nếu tồn kho không đủ cho số lượng đang đặt. */
    private boolean duTonKho;
  }
}
