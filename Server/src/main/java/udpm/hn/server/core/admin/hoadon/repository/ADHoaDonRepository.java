package udpm.hn.server.core.admin.hoadon.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonXuatExcelRequest;
import udpm.hn.server.core.admin.hoadon.dto.response.HoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.XuatExcelHoaDonResponse;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.repository.HoaDonRepository;

import java.util.List;

public interface ADHoaDonRepository extends HoaDonRepository {

    @Query(value = """
                    SELECT
                ROW_NUMBER() OVER (ORDER BY hd.ngay_tao DESC) AS orderNumber,
                hd.id,
                hd.ma_hoa_don,
                hd.ho_va_ten_khach_hang,
                hd.so_dien_thoai_khach_hang,
                nv.ho_va_ten,
                hd.loai_hoa_don,
                hd.tong_tien_sau_giam,
                hd.trang_thai_hoa_don,
                hd.ngay_tao
            FROM hoa_don hd

            JOIN nhan_vien nv ON nv.id = hd.nhan_vien_id
            WHERE hd.trang_thai_hoa_don != 'TAO_MOI' and  (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
                AND (:#{#request.ngayBatDau} IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
                AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
                AND (:#{#request.loaiHoaDon} IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
                AND (:#{#request.trangThaiHoaDon} IS NULL OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon})
            ORDER BY hd.ngay_tao DESC
            """, countQuery = """
                    SELECT
               count(*)
                    FROM hoa_don hd
                   JOIN nhan_vien nv ON nv.id = hd.nhan_vien_id
                    WHERE hd.trang_thai_hoa_don != 'TAO_MOI' and  (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))


                AND (:#{#request.ngayBatDau} IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
                AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})

                AND (:#{#request.loaiHoaDon} IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})

                AND (:#{#request.trangThaiHoaDon} IS NULL OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon})
                    ORDER BY hd.ngay_tao DESC
            """, nativeQuery = true)
    Page<HoaDonResponse> getAllHoaDon(Pageable pageable, SearchHoaDonRequest request);

    @Query(value = """
                 SELECT
                            ROW_NUMBER() OVER (ORDER BY hd.ngay_tao DESC) AS orderNumber,

                            hd.ma_hoa_don,
                            hd.ho_va_ten_khach_hang,
                            hd.so_dien_thoai_khach_hang,
                            nv.ho_va_ten,
                            hd.loai_hoa_don,
                            hd.tong_tien_sau_giam,
                            hd.trang_thai_hoa_don,
                            hd.ngay_tao
                        FROM hoa_don hd

                        JOIN nhan_vien nv ON nv.id = hd.nhan_vien_id
                        WHERE  hd.trang_thai_hoa_don != 'TAO_MOI' and (:#{#request.maHoaDon} IS NULL OR hd.ma_hoa_don LIKE CONCAT('%', :#{#request.maHoaDon}, '%'))
                            AND (:#{#request.ngayBatDau} IS NULL OR hd.ngay_tao >= :#{#request.ngayBatDau})
                            AND (:#{#request.ngayKetThuc} IS NULL OR hd.ngay_tao <= :#{#request.ngayKetThuc})
                            AND (:#{#request.loaiHoaDon} IS NULL OR hd.loai_hoa_don = :#{#request.loaiHoaDon})
                            AND (:#{#request.trangThaiHoaDon} IS NULL OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon})
                        ORDER BY hd.ngay_tao DESC
            """, nativeQuery = true)
    List<XuatExcelHoaDonResponse> xuatExcelHoaDon(SearchHoaDonXuatExcelRequest request);
}
