package udpm.hn.server.core.admin.banhang.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import udpm.hn.server.core.admin.banhang.dto.response.ADDiaChiKhachHangBanHangResponse;
import udpm.hn.server.core.admin.banhang.dto.response.CheckDotGiamGiaResponse;
import udpm.hn.server.core.admin.banhang.dto.response.ChonKhachHangResponse;
import udpm.hn.server.core.admin.banhang.dto.response.DanhSachHoaDonChoResponse;
import udpm.hn.server.core.admin.banhang.dto.response.KhachHangInfoDTO;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaThichHopResponse;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.entity.DotGiamGia;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.PhieuGiamGia;

@Mapper(componentModel = "spring")
public interface BanHangMapper {

    @Mapping(target = "soLuongSanPham", source = "soLuongSP")
    @Mapping(target = "idKhachHang", source = "hoaDon.khachHang.id")
    DanhSachHoaDonChoResponse hoaDonToDanhSachHoaDonChoResponse(HoaDon hoaDon, Long soLuongSP);

ChonKhachHangResponse hoaDonToChonKhachHangResponse(HoaDon hoaDon);

    PhieuGiamGiaThichHopResponse phieuGiamGiaToResponse(PhieuGiamGia phieuGiamGia);


    @Mapping(target = "diaChiList", ignore = true)
    @Mapping(target = "idKhachHang", source = "hoaDon.khachHang.id")
    KhachHangInfoDTO hoaDonToKhachHangInfo(HoaDon hoaDon);

    CheckDotGiamGiaResponse dotGiamGiaToCheckDotGiamGiaResponse(DotGiamGia dotGiamGia);
}


