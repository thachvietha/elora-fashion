package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.DotGiamGia;
import udpm.hn.server.repository.DotGiamGiaRepository;

@Component
public class CreateMaDotGiamGiaEntityListener {

    private static DotGiamGiaRepository repository;

    @Autowired
    public void setRepository(DotGiamGiaRepository repo) {
        CreateMaDotGiamGiaEntityListener.repository = repo;
    }

    @PrePersist
    public void prePersist(DotGiamGia entity) {
        if (entity.getMaDotGiamGia() == null || entity.getMaDotGiamGia().isEmpty()) {
            String lastCode = repository != null ? repository.findLastMaDotGiamGia() : null;
            entity.setMaDotGiamGia(generateNextCode(lastCode));
        }
    }

    private String generateNextCode(String lastCode) {
        if (lastCode == null || !lastCode.startsWith("DGG")) {
            return "DGG001";
        }

        try {
            String numberPart = lastCode.substring(3).replaceAll("\\D.*", "");
            long number = Long.parseLong(numberPart) + 1;
            return "DGG" + String.format("%03d", number);
        } catch (NumberFormatException e) {
            return "DGG001";
        }
    }
}
