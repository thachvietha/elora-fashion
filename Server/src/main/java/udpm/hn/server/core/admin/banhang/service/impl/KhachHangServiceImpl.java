package udpm.hn.server.core.admin.banhang.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.dto.request.SearchKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ThemKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.response.DanhSachHoaDonChoResponse;
import udpm.hn.server.core.admin.banhang.mapper.BanHangMapper;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangKhachHangRepository;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.core.admin.banhang.service.BanHangService;
import udpm.hn.server.core.admin.banhang.service.KhachHangService;
import udpm.hn.server.core.admin.khachhang.repository.ADKhachHangRepository;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.DiaChiRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.utils.Helper;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KhachHangServiceImpl implements KhachHangService {
    ADBanHangKhachHangRepository adBanHangKhachHangRepository;
    DiaChiRepository diaChiRepository;


    @Override
    public ResponseObject<?> getAllKhachHangBanHang(SearchKhachHangBanHangRequest request) {
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        Pageable pageable = Helper.createPageable(request, "ngay_tao");
        return new ResponseObject<>(
                PageableObject.of(adBanHangKhachHangRepository.getAllKhachHangBanHang(pageable, request)),
                HttpStatus.OK,
                "Lấy thành công khách hàng bán hàng thành công");
    }

    @Override
    public ResponseObject<?> themKhachHang(ThemKhachHangBanHangRequest request) {
        if (adBanHangKhachHangRepository.existsKhachHangByEmailIgnoreCase(
                Helper.normalizeSpace(request.getEmail()))) {
            return new ResponseObject<>(null, HttpStatus.CONFLICT, "Email này đã tồn tại trong hệ thống");
        }
        if (adBanHangKhachHangRepository.existsKhachHangBySoDienThoai(
                Helper.normalizeSpace(request.getSoDienThoai()))) {
            return new ResponseObject<>(
                    null, HttpStatus.CONFLICT, "Số điện thoại này đã tồn tại trong hệ thống");
        }
        KhachHang khachHang = new KhachHang();
        khachHang.setHoVaTen(Helper.normalizeSpace(request.getHoVaTen()));
        khachHang.setNgaySinh(request.getNgaySinh());
        khachHang.setGioiTinh(request.getGioiTinh());
        khachHang.setEmail(Helper.normalizeSpace(request.getEmail()));
        khachHang.setSoDienThoai(Helper.normalizeSpace(request.getSoDienThoai()));

        khachHang.setAnhKhachHang(Helper.DEFAULT_AVATAR_URL);

        adBanHangKhachHangRepository.save(khachHang);
        if (request.getDiaChiRequests() != null) {

            DiaChi diaChi =
                    DiaChi.builder()
                            .diaChiChiTiet(request.getDiaChiRequests().getDiaChiChiTiet())
                            .diaChiMacDinh(request.getDiaChiRequests().getDiaChiMacDinh())
                            .maTinhThanh(request.getDiaChiRequests().getMaTinhThanh())
                            .tinhThanh(request.getDiaChiRequests().getTinhThanh())
                            .maPhuongXa(request.getDiaChiRequests().getMaPhuongXa())
                            .phuongXa(request.getDiaChiRequests().getPhuongXa())
                            .khachHang(khachHang)
                            .build();

            diaChiRepository.save(diaChi);
        }
        return new ResponseObject<>(null, HttpStatus.OK, "Thêm khách hàng thành công");
    }

}
