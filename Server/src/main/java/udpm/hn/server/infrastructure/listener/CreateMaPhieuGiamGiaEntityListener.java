package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.PhieuGiamGia;
import udpm.hn.server.repository.PhieuGiamGiaRepository;

@Component
public class CreateMaPhieuGiamGiaEntityListener {

  private static PhieuGiamGiaRepository repository;

  @Autowired
  public void setRepository(@Qualifier("phieuGiamGiaRepository") PhieuGiamGiaRepository repo) {
    CreateMaPhieuGiamGiaEntityListener.repository = repo;
  }

  @PrePersist
  public void prePersist(PhieuGiamGia entity) {

    // ✅ Lấy thời gian Việt Nam chuẩn
    LocalDateTime nowVN = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));

    if (entity.getThoiGianBatDau() == null) {
      entity.setThoiGianBatDau(nowVN);
    }
    if (entity.getThoiGianKetThuc() == null) {
      entity.setThoiGianKetThuc(nowVN.plusDays(7));
    }

    // ✅ Sinh mã tuần tự: PGG001, PGG002, PGG003...
    if (entity.getMaPhieuGiamGia() == null || entity.getMaPhieuGiamGia().isEmpty()) {
      String lastCode = repository.findLastMaPhieuGiamGia();
      entity.setMaPhieuGiamGia(generateNextCode(lastCode));
    }
  }

  private String generateNextCode(String lastCode) {
    if (lastCode == null || !lastCode.startsWith("PGG")) {
      return "PGG001";
    }

    try {
      // Chỉ lấy phần số SAU chữ "PGG"
      String numberPart =
          lastCode.substring(3).replaceAll("\\D.*", ""); // bỏ mọi thứ sau ký tự không phải số
      long number = Long.parseLong(numberPart) + 1;
      return "PGG" + String.format("%03d", number); // PGG001, PGG002...
    } catch (NumberFormatException e) {
      return "PGG001";
    }
  }
}
