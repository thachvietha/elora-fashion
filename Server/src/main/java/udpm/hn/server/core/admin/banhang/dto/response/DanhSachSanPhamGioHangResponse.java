package udpm.hn.server.core.admin.banhang.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import udpm.hn.server.infrastructure.constant.EntityStatus;

@Setter
@Getter

@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DanhSachSanPhamGioHangResponse {
    Long orderNumber;
    String id;
    String duongDanAnh;
    String maSanPhamChiTiet;
    String tenSanPham;
    String tenMauSac;
    String tenKichCo;
    BigDecimal donGia;
    Long soLuong;
    BigDecimal thanhTien;
    Long soLuongKho;
    BigDecimal giaBan;
    BigDecimal giaBanTruocGiam;
    Double giaTriGiamGia;
    Long ngayTao;

    // Biến này để dạng List để trả JSON mảng cho Frontend dễ map dữ liệu
    List<String> dggId;

    // CONSTRUCTOR CHO HIBERNATE (Khớp 100% với 16 trường trong select query)
    public DanhSachSanPhamGioHangResponse(
            Long orderNumber,
            String id,
            String duongDanAnh,
            String maSanPhamChiTiet,
            String tenSanPham,
            String tenMauSac,
            String tenKichCo,
            BigDecimal donGia,
            Long soLuong,
            BigDecimal thanhTien,
            Long soLuongKho,
            BigDecimal giaBan,
            BigDecimal giaBanTruocGiam,
            Double giaTriGiamGia,
            Long ngayTao,
            String dggId
    ) {
        this.orderNumber = orderNumber;
        this.id = id;
        this.duongDanAnh = duongDanAnh;
        this.maSanPhamChiTiet = maSanPhamChiTiet;
        this.tenSanPham = tenSanPham;
        this.tenMauSac = tenMauSac;
        this.tenKichCo = tenKichCo;
        this.donGia = donGia;
        this.soLuong = soLuong;
        this.thanhTien = thanhTien;
        this.soLuongKho = soLuongKho;
        this.giaBan = giaBan;
        this.giaBanTruocGiam = giaBanTruocGiam;
        this.giaTriGiamGia = giaTriGiamGia;
        this.ngayTao = ngayTao;


        if (dggId != null && !dggId.trim().isEmpty()) {
            this.dggId = Arrays.asList(dggId.split(","));
        } else {
            this.dggId = new ArrayList<>();
        }
    }



}
