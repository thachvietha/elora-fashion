package udpm.hn.server.core.admin.banhang.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import udpm.hn.server.core.admin.banhang.dto.response.ChonKhachHangResponse;
import udpm.hn.server.core.admin.banhang.dto.response.DanhSachHoaDonChoResponse;
import udpm.hn.server.core.admin.banhang.dto.response.DanhSachSanPhamGioHangResponse;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaThichHopResponse;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.PhieuGiamGia;

@Mapper(componentModel = "spring")
public interface BanHangMapper {

    @Mapping(target = "soLuongSanPham", source = "soLuongSP")

    DanhSachHoaDonChoResponse hoaDonToDanhSachHoaDonChoResponse(HoaDon hoaDon, Long soLuongSP);

ChonKhachHangResponse hoaDonToChonKhachHangResponse(HoaDon hoaDon);

    PhieuGiamGiaThichHopResponse phieuGiamGiaToResponse(PhieuGiamGia phieuGiamGia);
}


