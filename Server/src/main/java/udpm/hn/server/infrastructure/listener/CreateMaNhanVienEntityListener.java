package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.repository.NhanVienRepository;

@Component
public class CreateMaNhanVienEntityListener {

    private static ApplicationContext applicationContext;

    @Autowired
    public void setApplicationContext(ApplicationContext context) {
        CreateMaNhanVienEntityListener.applicationContext = context;
    }

    @PrePersist
    public void prePersist(NhanVien entity) {
        if (entity.getMaNhanVien() != null && !entity.getMaNhanVien().trim().isEmpty()) {
            return;
        }

        try {
            NhanVienRepository repo = applicationContext
                    .getBean("nhanVienRepository", NhanVienRepository.class);

            String lastCode = repo.findLastMaNhanVien();
            String newCode = generateNextCode(lastCode);

            entity.setMaNhanVien(newCode);

        } catch (Exception e) {
            e.printStackTrace(); // Để xem lỗi trong console
            entity.setMaNhanVien("NV001"); // fallback
        }
    }

    private String generateNextCode(String lastCode) {
        if (lastCode == null || !lastCode.startsWith("NV")) {
            return "NV001";
        }
        try {
            String numberPart = lastCode.substring(2).replaceAll("\\D", "");
            long number = Long.parseLong(numberPart) + 1;
            return "NV" + String.format("%03d", number);
        } catch (Exception e) {
            return "NV001";
        }
    }
}