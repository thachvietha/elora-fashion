package udpm.hn.server.core.customer.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.SanPham;

@Repository
public interface GoiYRepository extends JpaRepository<SanPham, String> {

  @Query(
      value =
          """
          SELECT sp.id, sp.ma_san_pham, sp.ten_san_pham,
                 MIN(spct.gia_ban) AS min_gia_ban,
                 MAX(spct.gia_ban) AS max_gia_ban,
                 (SELECT MIN(ha.duong_dan_anh) FROM hinh_anh ha
                  JOIN san_pham_chi_tiet ha_spct ON ha_spct.id = ha.san_pham_chi_tiet_id
                  WHERE ha_spct.san_pham_id = sp.id AND ha.la_anh_chinh = 1 LIMIT 1) AS hinh_anh,
                 COALESCE(sp.diem_trung_binh, 0) AS diem_trung_binh,
                 COALESCE(sp.so_luong_danh_gia, 0) AS so_luong_danh_gia,
                 th.ten_thuong_hieu, cl.ten_chat_lieu
          FROM san_pham sp
          JOIN san_pham_chi_tiet spct ON spct.san_pham_id = sp.id AND spct.so_luong > 0
          LEFT JOIN thuong_hieu th ON th.id = sp.thuong_hieu_id
          LEFT JOIN chat_lieu cl ON cl.id = sp.chat_lieu_id
          WHERE sp.trang_thai = 0
          AND (:gioiTinhIds IS NULL OR FIND_IN_SET(sp.gioi_tinh_id, :gioiTinhIds) > 0)
          AND (:phongCachIds IS NULL OR FIND_IN_SET(sp.phong_cach_id, :phongCachIds) > 0)
          AND (:chatLieuIds IS NULL OR FIND_IN_SET(sp.chat_lieu_id, :chatLieuIds) > 0)
          AND (:coAoIds IS NULL OR FIND_IN_SET(sp.co_ao_id, :coAoIds) > 0)
          AND (:ongTayAoIds IS NULL OR FIND_IN_SET(sp.ong_tay_ao_id, :ongTayAoIds) > 0)
          AND (:hoaTietIds IS NULL OR FIND_IN_SET(sp.hoa_tiet_id, :hoaTietIds) > 0)
          AND (:kieuDangIds IS NULL OR FIND_IN_SET(sp.kieu_dang_id, :kieuDangIds) > 0)
          AND (:mauSacIds IS NULL OR FIND_IN_SET(spct.mau_sac_id, :mauSacIds) > 0)
          GROUP BY sp.id, sp.ma_san_pham, sp.ten_san_pham, th.ten_thuong_hieu, cl.ten_chat_lieu, sp.diem_trung_binh, sp.so_luong_danh_gia
          HAVING (:giaMin IS NULL OR :giaMin <= 0 OR MAX(spct.gia_ban) >= :giaMin)
          AND (:giaMax IS NULL OR :giaMax <= 0 OR MIN(spct.gia_ban) <= :giaMax)
          ORDER BY sp.diem_trung_binh DESC, sp.so_luong_danh_gia DESC
          LIMIT 10
          """,
      nativeQuery = true)
  List<Object[]> findRecommendedProducts(
      @Param("gioiTinhIds") String gioiTinhIds,
      @Param("phongCachIds") String phongCachIds,
      @Param("chatLieuIds") String chatLieuIds,
      @Param("coAoIds") String coAoIds,
      @Param("ongTayAoIds") String ongTayAoIds,
      @Param("hoaTietIds") String hoaTietIds,
      @Param("kieuDangIds") String kieuDangIds,
      @Param("mauSacIds") String mauSacIds,
      @Param("giaMin") BigDecimal giaMin,
      @Param("giaMax") BigDecimal giaMax);

}
