package udpm.hn.server.infrastructure.config.database.repository;

import java.util.Optional;
import udpm.hn.server.entity.VaiTro;
import udpm.hn.server.repository.VaiTroRepository;

public interface DBVaiTroRepository extends VaiTroRepository {

  Optional<VaiTro> findByMaVaiTro(String maVaiTro);
}
