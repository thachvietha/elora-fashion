package udpm.hn.server.infrastructure.constant;

public enum EntityTrangThaiDotGiamGia {
  COMING_SOON("Sắp diễn ra"),     // Sắp diễn ra
  ONGOING("Đang diễn ra"),         // Đang diễn ra
  EXPIRED("Kết thúc"),             // Kết thúc
  PAUSED("Tạm dừng"),
  CANCELLED("Bị hủy");

  private final String description;

  EntityTrangThaiDotGiamGia(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }
}
