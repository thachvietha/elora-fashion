package udpm.hn.server.core.admin.nhanvien.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import udpm.hn.server.core.admin.nhanvien.dto.response.VaiTroCombobox;
import udpm.hn.server.entity.VaiTro;
import udpm.hn.server.repository.VaiTroRepository;

public interface ADVaiTroExtendRepository extends VaiTroRepository {
  @Query(
      value =
          """
    select vt.id as value,
           vt.ten_vai_tro as label
    from vai_tro vt
    where vt.trang_thai = 0
    order by vt.ngay_tao desc
""",
      nativeQuery = true)
  List<VaiTroCombobox> getVaiTroCombobox();

  Optional<VaiTro> findByTenVaiTroIgnoreCase(String tenVaiTro);
}
