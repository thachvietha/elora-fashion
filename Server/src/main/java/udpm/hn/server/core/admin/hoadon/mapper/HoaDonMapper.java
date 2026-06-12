package udpm.hn.server.core.admin.hoadon.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import udpm.hn.server.core.admin.hoadon.dto.response.HoaDonDetailResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.InThongTinHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.LichSuThanhToanHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.ThongTinSanPhamInHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.ThuocTinhComboboxResponse;
import udpm.hn.server.entity.HinhThucThanhToan;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.KichCo;
import udpm.hn.server.entity.MauSac;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HoaDonMapper {
    @Mapping(source = "phieuGiamGia.maPhieuGiamGia",target = "maPhieuGiamGia")
    @Mapping(source = "phieuGiamGia.loaiGiamGia",target = "loaiGiamGia")
    @Mapping(source = "phieuGiamGia.giaTriGiam",target = "giaTriGiam")
    HoaDonDetailResponse hoaDonToHoaDonDetailResponse(HoaDon don);
@Mapping(source = "phuongThucThanhToan.tenPhuongThuc",target = "tenPhuongThuc")
@Mapping(source = "phuongThucThanhToan.anhDaiDien",target = "anhDaiDien")
    LichSuThanhToanHoaDonResponse hinhThucThanhToanToLichSuThanhToanHoaDonResponse(HinhThucThanhToan hinhThucThanhToan);

    List<LichSuThanhToanHoaDonResponse> hinhThucThanhToanToLichSuThanhToanHoaDonResponse(List<HinhThucThanhToan> hinhThucThanhToan);

    @Mapping(source = "id", target = "value")
    @Mapping(source = "tenMauSac", target = "label")
    ThuocTinhComboboxResponse mauSacToThuocTinhComboboxResponse(MauSac mauSac);


    @Mapping(source = "id", target = "value")
    @Mapping(source = "tenKichCo", target = "label")
    ThuocTinhComboboxResponse kichCoToThuocTinhComboboxResponse(KichCo kichCo);


    List<ThuocTinhComboboxResponse> mauSacToThuocTinhComboboxResponse(List<MauSac> mauSac);

    List<ThuocTinhComboboxResponse> kichCoToThuocTinhComboboxResponse(List<KichCo> kichCo);

    @Mapping(target = "maPhieuGiamGia", source = "phieuGiamGia.maPhieuGiamGia")
    InThongTinHoaDonResponse hoaDonToInThongTinHoaDonResponse(HoaDon hoaDon);

    @Mapping(target = "stt", ignore = true)
    @Mapping(target = "tenSanPham", source = "sanPhamChiTiet.sanPham.tenSanPham")
    @Mapping(target = "tenMauSac", source = "sanPhamChiTiet.mauSac.tenMauSac")
    @Mapping(target = "tenKichCo", source = "sanPhamChiTiet.kichCo.tenKichCo")
    ThongTinSanPhamInHoaDonResponse hoaDonChiTietToThongTinSanPhamInHoaDonResponse(HoaDonChiTiet hdct);
}
