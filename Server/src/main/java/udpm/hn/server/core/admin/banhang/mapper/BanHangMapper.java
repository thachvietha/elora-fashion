package udpm.hn.server.core.admin.banhang.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import udpm.hn.server.core.admin.banhang.dto.response.DanhSachHoaDonChoResponse;
import udpm.hn.server.entity.HoaDon;

@Mapper(componentModel = "spring")
public interface BanHangMapper {

    @Mapping(target = "soLuongSanPham", source = "soLuongSP")
    DanhSachHoaDonChoResponse hoaDonToDanhSachHoaDonChoResponse(HoaDon hoaDon, Long soLuongSP);
}
