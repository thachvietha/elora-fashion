package udpm.hn.server.core.admin.banhang.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.admin.banhang.dto.request.SearchChinhSuaThongTinRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.response.ADDiaChiKhachHangBanHangResponse;
import udpm.hn.server.core.admin.banhang.dto.response.KhachHangBanHangResponse;
import udpm.hn.server.repository.KhachHangRepository;

public interface ADBanHangKhachHangRepository extends KhachHangRepository {
    boolean existsKhachHangByEmailIgnoreCase(String email);

    boolean existsKhachHangBySoDienThoai(String sdt);
    @Query(
            value = """
            SELECT
                ROW_NUMBER() OVER (ORDER BY kh.ngay_tao DESC) AS orderNumber,
                kh.id,
                kh.ho_va_ten,
                kh.so_dien_thoai,
                kh.email,
                dc.id AS diaChiId,
                dc.dia_chi_chi_tiet,
                dc.ma_tinh_thanh,
                dc.tinh_thanh,
                dc.ma_phuong_xa,
                dc.phuong_xa,
                dc.dia_chi_mac_dinh
            FROM khach_hang kh
           
            LEFT JOIN dia_chi dc ON dc.khach_hang_id = kh.id AND dc.dia_chi_mac_dinh = 1
            WHERE kh.trang_thai = 0
            AND (
                :#{#request.tenOrSdt} IS NULL
                OR kh.ho_va_ten LIKE CONCAT('%', :#{#request.tenOrSdt}, '%')
                OR kh.so_dien_thoai LIKE CONCAT('%', :#{#request.tenOrSdt}, '%')
            )
            ORDER BY kh.ngay_tao DESC
            """,
            countQuery = """
            SELECT count(DISTINCT kh.id)
            FROM khach_hang kh
            LEFT JOIN dia_chi dc ON dc.khach_hang_id = kh.id AND dc.dia_chi_mac_dinh = 1
            WHERE kh.trang_thai = 0
            AND (
                :#{#request.tenOrSdt} IS NULL
                OR kh.ho_va_ten LIKE CONCAT('%', :#{#request.tenOrSdt}, '%')
                OR kh.so_dien_thoai LIKE CONCAT('%', :#{#request.tenOrSdt}, '%')
            )
            """,
            nativeQuery = true)
    Page<KhachHangBanHangResponse> getAllKhachHangBanHang(Pageable pageable, SearchKhachHangBanHangRequest request);


    @Query(
            value =
                    """
                      SELECT
                
                          dc.id,
                          dc.dia_chi_chi_tiet,
                          dc.ma_tinh_thanh,
                          dc.tinh_thanh,
                          dc.ma_phuong_xa,
                          dc.phuong_xa,
                          dc.dia_chi_mac_dinh
                    
                      FROM dia_chi dc
                      join khach_hang kh on kh.id=dc.khach_hang_id
                      WHERE dc.khach_hang_id =:id
                      ORDER BY dc.dia_chi_mac_dinh DESC, dc.ngay_tao DESC
                      """,
            countQuery =
                    """
                              SELECT COUNT(*)
                                   FROM dia_chi dc
                      join khach_hang kh on kh.id=dc.khach_hang_id
                      WHERE dc.khach_hang_id =:id
                      ORDER BY dc.dia_chi_mac_dinh DESC, dc.ngay_tao DESC
                              """,
            nativeQuery = true)
    Page<ADDiaChiKhachHangBanHangResponse> getAllDiaChiKhachHangBanHang(
            Pageable pageable, SearchChinhSuaThongTinRequest request, @Param("id") String id);

    @Modifying
    @Query(
            """
                      UPDATE DiaChi dc
                      SET dc.diaChiMacDinh = false
                      WHERE dc.khachHang.id is null  or dc.khachHang.id=:id
                      AND dc.diaChiMacDinh = true
                  """)
    void resetDiaChiMacDinhBanHang(@Param("id") String id);
}
