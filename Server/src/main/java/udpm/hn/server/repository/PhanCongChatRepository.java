package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.PhanCongChat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PhanCongChatRepository extends JpaRepository<PhanCongChat, String> {
    Optional<PhanCongChat> findByPhienChatId(String phienChatId);

    List<PhanCongChat> findByPhienChatIdIn(List<String> phienChatIds);

    @Query("""
            SELECT pcc
            FROM PhanCongChat pcc
            WHERE pcc.nhanVien.id = :nhanVienId
              AND pcc.thoiGianPhanCong <= :denThoiGian
              AND (pcc.thoiGianBoPhanCong IS NULL OR pcc.thoiGianBoPhanCong >= :tuThoiGian)
            """)
    List<PhanCongChat> findAssignmentsOverlappingShift(
            @Param("nhanVienId") String nhanVienId,
            @Param("tuThoiGian") LocalDateTime tuThoiGian,
            @Param("denThoiGian") LocalDateTime denThoiGian
    );

    @Query("""
            SELECT pcc
            FROM PhanCongChat pcc
            JOIN pcc.nhanVien nv
            JOIN nv.vaiTro vt
            WHERE vt.maVaiTro = :maVaiTro
              AND pcc.thoiGianPhanCong < :denThoiGian
              AND (pcc.thoiGianBoPhanCong IS NULL OR pcc.thoiGianBoPhanCong >= :tuThoiGian)
            """)
    List<PhanCongChat> findAssignmentsByRoleOverlappingTimeRange(
            @Param("maVaiTro") String maVaiTro,
            @Param("tuThoiGian") LocalDateTime tuThoiGian,
            @Param("denThoiGian") LocalDateTime denThoiGian
    );
}
