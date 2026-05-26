package udpm.hn.server.core.admin.hoadon.mapper;

import org.mapstruct.Mapper;
import udpm.hn.server.core.admin.hoadon.dto.response.HoaDonDetailResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.LichSuThanhToanHoaDonResponse;
import udpm.hn.server.entity.HinhThucThanhToan;
import udpm.hn.server.entity.HoaDon;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HoaDonMapper {
    HoaDonDetailResponse hoaDonToHoaDonDetailResponse(HoaDon don);
    LichSuThanhToanHoaDonResponse hinhThucThanhToanToLichSuThanhToanHoaDonResponse(HinhThucThanhToan hinhThucThanhToan);
    List<LichSuThanhToanHoaDonResponse> hinhThucThanhToanToLichSuThanhToanHoaDonResponse(List<HinhThucThanhToan> hinhThucThanhToan);
}
