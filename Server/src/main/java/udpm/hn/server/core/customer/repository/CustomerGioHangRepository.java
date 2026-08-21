package udpm.hn.server.core.customer.repository;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.SanPhamChiTiet;

@Repository
public interface CustomerGioHangRepository extends JpaRepository<SanPhamChiTiet, String> {

  @Query(
      value =
          """
        SELECT
            spct.so_luong AS soLuong,
            spct.gia_ban AS giaBan,
            COALESCE(
                (
                    SELECT ROUND(AVG(ctdgg.gia_ban_sau_giam), 0)
                    FROM chi_tiet_dot_giam_gia ctdgg
                    JOIN dot_giam_gia dgg ON dgg.id = ctdgg.dot_giam_gia_id
                    WHERE ctdgg.san_pham_chi_tiet_id = spct.id
                      AND ctdgg.trang_thai = 0
                      AND dgg.trang_thai = 0
                      AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                      AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
                ),
                spct.gia_ban
            ) AS giaBanSauGiam,
            spct.trang_thai AS variantTrangThai,
            sp.trang_thai AS productTrangThai
        FROM san_pham_chi_tiet spct
        JOIN san_pham sp ON sp.id = spct.san_pham_id
        WHERE spct.id = :variantId
        LIMIT 1
    """,
      nativeQuery = true)
  Optional<VariantStockInfo> getStockAndPriceByVariantId(@Param("variantId") String variantId);

  interface VariantStockInfo {
    Long getSoLuong();

    BigDecimal getGiaBan();

    BigDecimal getGiaBanSauGiam();

    Integer getVariantTrangThai();

    Integer getProductTrangThai();
  }
}
