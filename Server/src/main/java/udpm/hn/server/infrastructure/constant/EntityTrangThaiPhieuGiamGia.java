package udpm.hn.server.infrastructure.constant;

public enum EntityTrangThaiPhieuGiamGia {
  CHUA_KICH_HOAT, // Phiếu đã tạo nhưng chưa cho phép sử dụng (chưa tới ngày / chưa bật)

  DANG_AP_DUNG, // Phiếu đang có hiệu lực, người dùng có thể sử dụng

  HET_HAN, // Phiếu đã quá thời gian sử dụng

  HET_LUOT, // Phiếu đã dùng hết số lần cho phép
}
