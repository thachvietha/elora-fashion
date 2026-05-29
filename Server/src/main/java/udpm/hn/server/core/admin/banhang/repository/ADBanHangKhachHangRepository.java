package udpm.hn.server.core.admin.banhang.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import udpm.hn.server.core.admin.banhang.dto.request.SearchKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.response.KhachHangBanHangResponse;
import udpm.hn.server.repository.KhachHangRepository;

public interface ADBanHangKhachHangRepository extends KhachHangRepository {
    boolean existsKhachHangByEmailIgnoreCase(String email);

    boolean existsKhachHangBySoDienThoai(String sdt);
    @Query(
            value =
                    """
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
                            LEFT JOIN dia_chi dc ON dc.khach_hang_id = kh.id 
                            WHERE 1=1     and  kh.trang_thai=0
          
                            AND (
                                :#{#request.tenOrSdt} IS NULL
                                OR kh.ho_va_ten LIKE CONCAT('%', :#{#request.tenOrSdt}, '%')
                                OR kh.so_dien_thoai LIKE CONCAT('%', :#{#request.tenOrSdt}, '%')
                           
                            )
          
                         
                            ORDER BY kh.ngay_tao DESC
                                    """,
            countQuery =
                    """
          SELECT count(*)
          FROM khach_hang kh
          LEFT JOIN dia_chi dc ON dc.khach_hang_id = kh.id 
          WHERE 1=1 and  kh.trang_thai=0
           AND (
                                :#{#request.tenOrSdt} IS NULL
                                OR kh.ho_va_ten LIKE CONCAT('%', :#{#request.tenOrSdt}, '%')
                                OR kh.so_dien_thoai LIKE CONCAT('%', :#{#request.tenOrSdt}, '%')
                           
                            )
          ORDER BY kh.ngay_tao DESC
                  """,
            nativeQuery = true)
    Page<KhachHangBanHangResponse>getAllKhachHangBanHang(Pageable pageable, SearchKhachHangBanHangRequest request);
}
