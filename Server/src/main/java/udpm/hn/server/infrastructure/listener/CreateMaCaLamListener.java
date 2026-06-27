package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.CaLam;
import udpm.hn.server.repository.CaLamRepository;

@Component
public class CreateMaCaLamListener {

    private static ApplicationContext applicationContext;

    @Autowired
    public void setApplicationContext(ApplicationContext context) {
        CreateMaCaLamListener.applicationContext = context;
    }

    @PrePersist
    public void prePersist(CaLam entity) {
        if (entity.getMaCaLam() == null || entity.getMaCaLam().isEmpty()) {
            CaLamRepository repository = applicationContext.getBean("caLamRepository", CaLamRepository.class);

            String lastCode = repository.findLastMaCaLam();
            String newCode = generateNextCode(lastCode);

            entity.setMaCaLam(newCode);
        }
    }

    private String generateNextCode(String lastCode) {
        if (lastCode == null || !lastCode.startsWith("MCL")) {
            return "MCL001";
        }

        try {
            int number = Integer.parseInt(lastCode.substring(3)) + 1;
            return "MCL" + String.format("%03d", number);
        } catch (Exception e) {
            return "MCL001";
        }
    }
}