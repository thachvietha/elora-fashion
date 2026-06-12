package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.repository.NhanVienRepository;


public class CreateMaNhanVienEntityListener {
    private static NhanVienRepository repository;

    @Autowired
    @Qualifier("nhanVienRepository")
    public void setRepository(NhanVienRepository repo) {
        CreateMaNhanVienEntityListener.repository = repo;
    }

    @PrePersist
    public void prePersist(NhanVien entity) {
        if (entity.getMaNhanVien() == null || entity.getMaNhanVien().isEmpty()) {
            String lastCode = repository != null ? repository.findLastMaNhanVien() : null;
            entity.setMaNhanVien(generateNextCode(lastCode));
        }
    }

    private String generateNextCode(String lastCode) {
        if (lastCode == null || !lastCode.startsWith("NV")) {
            return "NV001";
        }
        try {
            String numberPart = lastCode.substring(2).replaceAll("\\D.*", "");
            long number = Long.parseLong(numberPart) + 1;
            return "NV" + String.format("%03d", number);
        } catch (NumberFormatException e) {
            return "NV001";
        }
    }
}
