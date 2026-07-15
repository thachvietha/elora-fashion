package udpm.hn.server.infrastructure.constant;

public enum TrangThaiDanhGia {
  HIEN_THI, // AI: OK - hiển thị công khai
  AN, // AI: BAD/SPAM - ẩn khỏi public
  CHO_DUYET // AI lỗi/timeout - chờ admin duyệt thủ công
}
