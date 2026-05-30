package udpm.hn.server.core.admin.banhang.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import udpm.hn.server.core.admin.banhang.dto.request.ThemSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.response.ChonSanPhamResponse;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.HoaDonRepository;

import java.util.List;

public interface ADBanHangRepository extends HoaDonRepository {
    Long countByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon trangThaiHoaDon,EntityStatus entityStatus);
    List<HoaDon>findByTrangThaiHoaDon(EntityTrangThaiHoaDon trangThaiHoaDon);
    List<HoaDon>findByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon trangThaiHoaDon, EntityStatus trangThai);


    @Query(value = """
      SELECT
         ROW_NUMBER() OVER (ORDER BY spct.ngay_tao DESC) AS orderNumber,
         spct.id,
           spct.ma_san_pham_chi_tiet,
  
           ha.duong_dan_anh,
               sp.ten_san_pham,
           ms.ten_mau_sac,
           kc.ten_kich_co,
           spct.so_luong,
           spct.gia_ban,
      (
          SELECT MAX(spct1.gia_ban)
          FROM san_pham_chi_tiet spct1
          WHERE spct1.san_pham_id = spct.san_pham_id 
      ) AS max_gia_ban
            from san_pham_chi_tiet spct
            join san_pham sp on sp.id=spct.san_pham_id
            join mau_sac ms on ms.id=spct.mau_sac_id
            join kich_co kc on kc.id=spct.kich_co_id
            join hinh_anh ha on ha.san_pham_chi_tiet_id=spct.id
			where ha.la_anh_chinh=true and spct.trang_thai=0 and (
        :#{#request.tenOrMa} IS NULL
        OR sp.ten_san_pham LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
        OR sp.ma_san_pham LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
    )
    AND (
        :#{#request.mauSacId} IS NULL
        OR ms.id = :#{#request.mauSacId}
    )
    AND (
        :#{#request.kichCoId} IS NULL
        OR kc.id = :#{#request.kichCoId}
    )
    AND (
        :#{#request.donGiaFrom} IS NULL
        OR spct.gia_ban >= :#{#request.donGiaFrom}
    )
    AND (
        :#{#request.donGiaTo} IS NULL
        OR spct.gia_ban <= :#{#request.donGiaTo}
    )
                  order by spct.ngay_tao desc

""",countQuery = """
      SELECT
        count(*)
            from san_pham_chi_tiet spct
            join san_pham sp on sp.id=spct.san_pham_id
            join mau_sac ms on ms.id=spct.mau_sac_id
            join kich_co kc on kc.id=spct.kich_co_id
            join hinh_anh ha on ha.san_pham_chi_tiet_id=spct.id
			where ha.la_anh_chinh=true and spct.trang_thai=0 and (
        :#{#request.tenOrMa} IS NULL
        OR sp.ten_san_pham LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
        OR sp.ma_san_pham LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
    )
    AND (
        :#{#request.mauSacId} IS NULL
        OR ms.id = :#{#request.mauSacId}
    )
    AND (
        :#{#request.kichCoId} IS NULL
        OR kc.id = :#{#request.kichCoId}
    )
    AND (
        :#{#request.donGiaFrom} IS NULL
        OR spct.gia_ban >= :#{#request.donGiaFrom}
    )
    AND (
        :#{#request.donGiaTo} IS NULL
        OR spct.gia_ban <= :#{#request.donGiaTo}
    )
           

""",nativeQuery = true)
    Page<ChonSanPhamResponse>getAllChonSanPhamChoGioHang(Pageable pageable, ThemSanPhamGioHangRequest request);
}
