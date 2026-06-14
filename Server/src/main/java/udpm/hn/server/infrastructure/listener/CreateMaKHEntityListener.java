package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.repository.KhachHangRepository;

@Component
public class CreateMaKHEntityListener {
  private static ApplicationContext applicationContext;

  // 🔥 Thêm lock object để đồng bộ
  private static final Object LOCK = new Object();

  @Autowired
  public void setApplicationContext(ApplicationContext context) {
    CreateMaKHEntityListener.applicationContext = context;
  }

  @PrePersist
  public void prePersist(KhachHang entity) {
    if (entity.getMaKhachHang() == null || entity.getMaKhachHang().isEmpty()) {
      // 🔥 Đồng bộ hóa để tránh trùng lặp
      synchronized (LOCK) {
        KhachHangRepository repository = applicationContext.getBean("khachHangRepository", KhachHangRepository.class);

        // Lấy mã cuối cùng một lần nữa để đảm bảo
        String lastCode = repository.findLastMaKhachHang();
        String newCode = generateNextCode(lastCode);

        // Kiểm tra lại xem mã đã tồn tại chưa (phòng trường hợp)
        if (repository.findById(newCode).isPresent()) {
          // Nếu đã tồn tại, tìm mã tiếp theo
          int count = 1;
          while (repository.findById("KH" + String.format("%03d", count)).isPresent()) {
            count++;
          }
          newCode = "KH" + String.format("%03d", count);
        }

        entity.setMaKhachHang(newCode);
      }
    }
  }

  private String generateNextCode(String lastCode) {
    if (lastCode == null || !lastCode.startsWith("KH")) {
      return "KH001";
    }
    try {
      // Lấy phần số, bỏ qua các ký tự không phải số
      String numberPart = lastCode.substring(2).replaceAll("\\D.*", "");
      if (numberPart.isEmpty()) {
        return "KH001";
      }
      long number = Long.parseLong(numberPart) + 1;
      return "KH" + String.format("%03d", number);
    } catch (NumberFormatException e) {
      return "KH001";
    }
  }
}