package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import org.springframework.beans.factory.annotation.Autowired;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.utils.Helper;

public class CreateMaKHEntityListener {
  private static KhachHangRepository repository;

  @Autowired
  public void setRepository(KhachHangRepository repo) {
    CreateMaKHEntityListener.repository = repo;
  }

  @PrePersist
  public void prePersist(KhachHang entity) {
    if (entity.getMaKhachHang() == null || entity.getMaKhachHang().isEmpty()) {
      String lastCode = repository != null ? repository.findLastMaKhachHang() : null;
      entity.setMaKhachHang(generateNextCode(lastCode));
    }
  }

  private String generateNextCode(String lastCode) {
    if (lastCode == null || !lastCode.startsWith("KH")) {
      return "KH001";
    }
    try {
      String numberPart = lastCode.substring(2).replaceAll("\\D.*", "");
      long number = Long.parseLong(numberPart) + 1;
      return "KH" + String.format("%03d", number);
    } catch (NumberFormatException e) {
      return "KH001";
    }
  }
}
