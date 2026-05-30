package udpm.hn.server.core.admin.banhang.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.dto.request.ThemSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.response.DanhSachHoaDonChoResponse;
import udpm.hn.server.core.admin.banhang.mapper.BanHangMapper;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.core.admin.banhang.service.BanHangService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.utils.Helper;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BanHangServiceImpl implements BanHangService {
    ADBanHangRepository aDBanHangRepository;
    HoaDonChiTietRepository hoaDonChiTietRepository;
    BanHangMapper banHangMapper;

    @Override
    public ResponseObject<?> taoHoaDonCho() {
        if (aDBanHangRepository.countByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon.TAO_MOI,EntityStatus.ACTIVE) >= 5) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Chỉ được tạo tối đa 5 hóa đơn chờ");
        }
        HoaDon hoaDon = new HoaDon();
        hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.TAO_MOI);
        aDBanHangRepository.save(hoaDon);
        return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo hóa đơn chờ thành công");
    }
    @Override
    public ResponseObject<?> dahhSachHoaDonCho() {
        List<HoaDon> hoaDons = aDBanHangRepository.findByTrangThaiHoaDonAndTrangThai(
                EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE
        );

        List<DanhSachHoaDonChoResponse> listResponse = hoaDons.stream()
                .sorted(Comparator.comparing(HoaDon::getNgayTao))
                .map(hoaDon -> {
                    Long countChiTiet = hoaDonChiTietRepository.countByHoaDonId(hoaDon.getId());
                    return banHangMapper.hoaDonToDanhSachHoaDonChoResponse(hoaDon, countChiTiet);
                })
                .toList();

        return new ResponseObject<>(listResponse, HttpStatus.OK, "Lấy danh sách hóa đơn chờ thành công");
    }

    @Override
    public ResponseObject<?> xoaHoaDonCho(String id) {
        Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn chờ ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        if(hoaDon.getTrangThai().equals(EntityStatus.ACTIVE)){
            hoaDon.setTrangThai(EntityStatus.INACTIVE);
            aDBanHangRepository.save(hoaDon);
        }
        else{
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái để xóa hóa đơn ");
        }
        return new ResponseObject<>(null, HttpStatus.OK, "Xóa hóa đơn chờ thành công");
    }

    @Override
    public ResponseObject<?> chonSanPhamAddGioHang(ThemSanPhamGioHangRequest request) {
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        Pageable pageable = Helper.createPageable(request, "ngay_tao");
        return new ResponseObject<>(
                PageableObject.of(aDBanHangRepository.getAllChonSanPhamChoGioHang(pageable, request)),
                HttpStatus.OK,
                "Lấy thành công danh sách  sanr pham thành công");
    }
}
