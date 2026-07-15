package udpm.hn.server.core.admin.hoadon.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.admin.hoadon.dto.request.SanPhamHoaDonChiTietRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonSoLuongRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonXuatExcelRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchLichSuHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.response.HienThiSoLuongDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.HoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.LichSuThaoTacHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.SanPhamHoaDonChiTietResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.XuatExcelHoaDonResponse;
import udpm.hn.server.repository.HoaDonRepository;

public interface ADHoaDonRepository extends HoaDonRepository {

  @Query("SELECT hd FROM HoaDon hd WHERE hd.trangThaiHoaDon = :trangThai " +
         "AND hd.loaiHoaDon IN :loaiHoaDons AND hd.ngayCapNhat <= :ngayCapNhat")
  List<udpm.hn.server.entity.HoaDon> findHoaDonToAutoComplete(
      @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai,
      @Param("loaiHoaDons") List<udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon> loaiHoaDons,
      @Param("ngayCapNhat") Long ngayCapNhat);

  @Query(
      value =
          """
                    SELECT
                ROW_NUMBER() OVER (ORDER BY hd.ngay_tao ASC) AS orderNumber,
                hd.id,
                hd.ma_hoa_don,
                hd.ho_va_ten_khach_hang,
                hd.so_dien_thoai_khach_hang,
                nv.ho_va_ten,
                hd.loai_hoa_don,
                (hd.tong_tien_sau_giam + COALESCE(hd.phi_van_chuyen, 0)) AS tong_tien_sau_giam,
                hd.trang_thai_hoa_don,
                hd.ngay_tao,
                (CASE 
                    WHEN (SELECT COUNT(ht.id) FROM hinh_thuc_thanh_toan ht WHERE ht.hoa_don_id = hd.id) = 0 THEN 'PENDING'
                    WHEN EXISTS (SELECT 1 FROM hinh_thuc_thanh_toan ht WHERE ht.hoa_don_id = hd.id AND ht.trang_thai_thanh_toan != 'SUCCESS') THEN 'PENDING'
                    ELSE 'SUCCESS' 
                END) AS trang_thai_thanh_toan
            FROM hoa_don hd

           LEFT JOIN nhan_vien nv ON nv.id = hd.nhan_vien_id
            WHERE hd.trang_thai=0 and hd.trang_thai_hoa_don != 'TAO_MOI' and  (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
                AND (:#{#request.ngayBatDau} IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
                AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
                AND (:#{#request.loaiHoaDon} IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
                AND (:#{#request.trangThaiHoaDon} IS NULL OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon})
             AND (:#{#request.daHoanPhi} IS NULL OR hd.da_hoan_phi = :#{#request.daHoanPhi})
            ORDER BY hd.ngay_tao ASC
            """,
      countQuery =
          """
                    SELECT
               count(*)
                    FROM hoa_don hd
                   LEFT JOIN nhan_vien nv ON nv.id = hd.nhan_vien_id
                    WHERE  hd.trang_thai=0 and hd.trang_thai_hoa_don != 'TAO_MOI' and  (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))


                AND (:#{#request.ngayBatDau} IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
                AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})

                AND (:#{#request.loaiHoaDon} IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})

                AND (:#{#request.trangThaiHoaDon} IS NULL OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon})
                     AND (:#{#request.daHoanPhi} IS NULL OR hd.da_hoan_phi = :#{#request.daHoanPhi})
                    ORDER BY hd.ngay_tao ASC
            """,
      nativeQuery = true)
  Page<HoaDonResponse> getAllHoaDon(Pageable pageable, SearchHoaDonRequest request);

  @Query(
      value =
          """
                    SELECT
                ROW_NUMBER() OVER (ORDER BY hd.ngay_tao DESC) AS orderNumber,
                hd.id,
                hd.ma_hoa_don,
                hd.ho_va_ten_khach_hang,
                hd.so_dien_thoai_khach_hang,
                nv.ho_va_ten,
                hd.loai_hoa_don,
                (hd.tong_tien_sau_giam + COALESCE(hd.phi_van_chuyen, 0)) AS tong_tien_sau_giam,
                hd.trang_thai_hoa_don,
                hd.ngay_tao
            FROM hoa_don hd

           LEFT JOIN nhan_vien nv ON nv.id = hd.nhan_vien_id
            WHERE hd.trang_thai=0 and hd.trang_thai_hoa_don != 'TAO_MOI'
                AND (:#{#request.maHoaDon} IS NULL OR :#{#request.maHoaDon} = '' OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
                AND (:#{#request.ngayBatDau} IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
                AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
                AND (:#{#request.loaiHoaDon} IS NULL OR :#{#request.loaiHoaDon} = '' OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
                AND (:#{#request.trangThaiHoaDon} IS NULL OR :#{#request.trangThaiHoaDon} = '' OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon})
                AND (:#{#request.daHoanPhi} IS NULL OR :#{#request.daHoanPhi} = '' OR hd.da_hoan_phi = :#{#request.daHoanPhi})
            ORDER BY hd.ngay_tao DESC
            """,
      countQuery =
          """
                    SELECT count(*)
                    FROM hoa_don hd
                   LEFT JOIN nhan_vien nv ON nv.id = hd.nhan_vien_id
                    WHERE hd.trang_thai=0 and hd.trang_thai_hoa_don != 'TAO_MOI'
                AND (:#{#request.maHoaDon} IS NULL OR :#{#request.maHoaDon} = '' OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
                AND (:#{#request.ngayBatDau} IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
                AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
                AND (:#{#request.loaiHoaDon} IS NULL OR :#{#request.loaiHoaDon} = '' OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
                AND (:#{#request.trangThaiHoaDon} IS NULL OR :#{#request.trangThaiHoaDon} = '' OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon})
                AND (:#{#request.daHoanPhi} IS NULL OR :#{#request.daHoanPhi} = '' OR hd.da_hoan_phi = :#{#request.daHoanPhi})
            """,
      nativeQuery = true)
  Page<HoaDonResponse> getAllHoaDonV2(Pageable pageable, SearchHoaDonRequest request);

  @Query(
      value =
          """
                 SELECT
                            ROW_NUMBER() OVER (ORDER BY hd.ngay_tao DESC) AS orderNumber,

                            hd.ma_hoa_don,
                            hd.ho_va_ten_khach_hang,
                            hd.so_dien_thoai_khach_hang,
                            nv.ho_va_ten,
                            hd.loai_hoa_don,
                            (hd.tong_tien_sau_giam + COALESCE(hd.phi_van_chuyen, 0)) AS tong_tien_sau_giam,
                            hd.trang_thai_hoa_don,
                            hd.ngay_tao
                        FROM hoa_don hd
                        JOIN nhan_vien nv ON nv.id = hd.nhan_vien_id
                        WHERE hd.trang_thai=0 and hd.trang_thai_hoa_don != 'TAO_MOI' and (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
                            AND (:#{#request.ngayBatDau} IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
                            AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
                            AND (:#{#request.loaiHoaDon} IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
                            AND (:#{#request.trangThaiHoaDon} IS NULL OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon})
                             AND (:#{#request.daHoanPhi} IS NULL OR hd.da_hoan_phi = :#{#request.daHoanPhi})
                        ORDER BY hd.ngay_tao DESC
            """,
      nativeQuery = true)
  List<XuatExcelHoaDonResponse> xuatExcelHoaDon(SearchHoaDonXuatExcelRequest request);

  @Query(
      value =
          """
SELECT
    ROW_NUMBER() OVER (ORDER BY hdct.ngay_tao DESC) AS orderNumber,
    sp.ma_san_pham,
    sp.ten_san_pham,
    ms.ten_mau_sac,
    kc.ten_kich_co,
    hdct.so_luong,
    hdct.don_gia,
    hdct.thanh_tien,
    (
        SELECT MAX(hdct2.don_gia)
        FROM hoa_don_chi_tiet hdct2
        JOIN hoa_don hd2 ON hd2.id = hdct2.hoa_don_id
        JOIN san_pham_chi_tiet spct2 ON spct2.id = hdct2.san_pham_chi_tiet_id
        WHERE hd2.id = :id
    ) AS max_don_gia

FROM hoa_don_chi_tiet hdct
JOIN hoa_don hd ON hd.id = hdct.hoa_don_id
JOIN san_pham_chi_tiet spct ON spct.id = hdct.san_pham_chi_tiet_id
JOIN san_pham sp ON sp.id = spct.san_pham_id
JOIN mau_sac ms ON ms.id = spct.mau_sac_id
JOIN kich_co kc ON kc.id = spct.kich_co_id
WHERE hd.id = :id
    AND (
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
        OR hdct.don_gia >= :#{#request.donGiaFrom}
    )
    AND (
        :#{#request.donGiaTo} IS NULL
        OR hdct.don_gia <= :#{#request.donGiaTo}
    )
ORDER BY hdct.ngay_tao DESC

""",
      countQuery =
          """
  SELECT
         count(*)
            FROM hoa_don_chi_tiet hdct
            join hoa_don hd on hd.id =hdct.hoa_don_id
            join san_pham_chi_tiet spct on spct.id=hdct.san_pham_chi_tiet_id
            join san_pham sp on sp.id=spct.san_pham_id
            join mau_sac ms on ms.id=spct.mau_sac_id
            join kich_co kc on kc.id=spct.kich_co_id
			where hd.id = :id
    AND (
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
        OR hdct.don_gia >= :#{#request.donGiaFrom}
    )
    AND (
        :#{#request.donGiaTo} IS NULL
        OR hdct.don_gia <= :#{#request.donGiaTo}
    )
                  order by hdct.ngay_tao desc
""",
      nativeQuery = true)
  Page<SanPhamHoaDonChiTietResponse> getSanPhamCtHoaDon(
      Pageable pageable, SanPhamHoaDonChiTietRequest request, @Param("id") String id);

  @Query(
      value =
          """
              SELECT
                     ROW_NUMBER() OVER (ORDER BY lshd.ngay_tao DESC) AS orderNumber,
                     lshd.id,
                     CASE 
                         WHEN nv.id IS NOT NULL THEN CONCAT(nv.ho_va_ten, ' - ', nv.ma_nhan_vien, ' - ', vt.ten_vai_tro)
                         WHEN kh.id IS NOT NULL THEN CONCAT(kh.ho_va_ten, ' - Khách hàng')
                         ELSE lshd.nguoi_tao 
                     END AS nguoi_tao,
                  lshd.hanh_dong,
                  lshd.ghi_chu,
                  lshd.thoi_gian_hanh_dong
                        FROM lich_su_hoa_don lshd
                        join hoa_don hd on hd.id =lshd.hoa_don_id
                        LEFT JOIN nhan_vien nv ON lshd.nguoi_tao = nv.email
                        LEFT JOIN vai_tro vt ON nv.vai_tro_id = vt.id
                        LEFT JOIN khach_hang kh ON lshd.nguoi_tao = kh.email
            			where hd.id=:id
                         AND (
                                  :#{#request.maOrTen} IS NULL
                                  OR CASE 
                                       WHEN nv.id IS NOT NULL THEN CONCAT(nv.ho_va_ten, ' - ', nv.ma_nhan_vien, ' - ', vt.ten_vai_tro)
                                       WHEN kh.id IS NOT NULL THEN CONCAT(kh.ho_va_ten, ' - Khách hàng')
                                       ELSE lshd.nguoi_tao 
                                     END LIKE CONCAT('%', :#{#request.maOrTen}, '%')
                              )
                           AND (
                                  :#{#request.hanhDong} IS NULL
                                  OR lshd.hanh_dong  LIKE CONCAT('%', :#{#request.hanhDong}, '%')
                              )

                              order by lshd.ngay_tao desc

            """,
      countQuery =
          """
  SELECT
       count(*)
            FROM lich_su_hoa_don lshd
            join hoa_don hd on hd.id =lshd.hoa_don_id
            LEFT JOIN nhan_vien nv ON lshd.nguoi_tao = nv.email
            LEFT JOIN vai_tro vt ON nv.vai_tro_id = vt.id
            LEFT JOIN khach_hang kh ON lshd.nguoi_tao = kh.email
			where hd.id=:id
             AND (
                      :#{#request.maOrTen} IS NULL
                      OR CASE 
                           WHEN nv.id IS NOT NULL THEN CONCAT(nv.ho_va_ten, ' - ', nv.ma_nhan_vien, ' - ', vt.ten_vai_tro)
                           WHEN kh.id IS NOT NULL THEN CONCAT(kh.ho_va_ten, ' - Khách hàng')
                           ELSE lshd.nguoi_tao 
                         END LIKE CONCAT('%', :#{#request.maOrTen}, '%')
                  )
               AND (
                      :#{#request.hanhDong} IS NULL
                      OR lshd.hanh_dong  LIKE CONCAT('%', :#{#request.hanhDong}, '%')
                  )
""",
      nativeQuery = true)
  Page<LichSuThaoTacHoaDonResponse> getLichSuThaoTacHoaDon(
      Pageable pageable, SearchLichSuHoaDonRequest request, @Param("id") String id);

  @Query(
      value =
          """
    SELECT
        (SELECT COUNT(*) FROM hoa_don hd
         WHERE hd.trang_thai_hoa_don = 'CHO_XAC_NHAN' AND hd.trang_thai = 0
           AND (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
           AND (:#{#request.ngayBatDau}  IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
           AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
           AND (:#{#request.loaiHoaDon}  IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
        ) AS soLuongChoXacNhan,

        (SELECT COUNT(*) FROM hoa_don hd
         WHERE hd.trang_thai_hoa_don = 'DA_XAC_NHAN' AND hd.trang_thai = 0
           AND (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
           AND (:#{#request.ngayBatDau}  IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
           AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
           AND (:#{#request.loaiHoaDon}  IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
        ) AS soLuongDaXacNhan,

        (SELECT COUNT(*) FROM hoa_don hd
         WHERE hd.trang_thai_hoa_don = 'CHO_GIAO_HANG' AND hd.trang_thai = 0
           AND (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
           AND (:#{#request.ngayBatDau}  IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
           AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
           AND (:#{#request.loaiHoaDon}  IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
        ) AS soLuongChoGiaoHang,

        (SELECT COUNT(*) FROM hoa_don hd
         WHERE hd.trang_thai_hoa_don = 'DANG_GIAO_HANG' AND hd.trang_thai = 0
           AND (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
           AND (:#{#request.ngayBatDau}  IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
           AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
           AND (:#{#request.loaiHoaDon}  IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
        ) AS soLuongDangGiaoHang,

        (SELECT COUNT(*) FROM hoa_don hd
         WHERE hd.trang_thai_hoa_don = 'DA_GIAO_HANG' AND hd.trang_thai = 0
           AND (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
           AND (:#{#request.ngayBatDau}  IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
           AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
           AND (:#{#request.loaiHoaDon}  IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
        ) AS soLuongDaGiaoHang,

        (SELECT COUNT(*) FROM hoa_don hd
         WHERE hd.trang_thai_hoa_don = 'DA_HOAN_THANH' AND hd.trang_thai = 0
           AND (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
           AND (:#{#request.ngayBatDau}  IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
           AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
           AND (:#{#request.loaiHoaDon}  IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
        ) AS soLuongDaHoanThanh,

        (SELECT COUNT(*) FROM hoa_don hd
         WHERE hd.trang_thai_hoa_don = 'DA_HUY' AND hd.trang_thai = 0
           AND (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
           AND (:#{#request.ngayBatDau}  IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
           AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
           AND (:#{#request.loaiHoaDon}  IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
        ) AS soLuongDaHuy,
        (SELECT COUNT(*) FROM hoa_don hd
         WHERE hd.da_hoan_phi = 'DA_HOAN_PHI' AND hd.trang_thai = 0
           AND (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
           AND (:#{#request.ngayBatDau}  IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
           AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
           AND (:#{#request.loaiHoaDon}  IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
        ) AS soLuongDaHoanPhi
""",
      nativeQuery = true)
  HienThiSoLuongDonResponse getHienThiSoLuong(SearchHoaDonSoLuongRequest request);
}
