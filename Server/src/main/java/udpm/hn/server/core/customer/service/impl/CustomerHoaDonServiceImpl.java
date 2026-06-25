package udpm.hn.server.core.customer.service.impl;

import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerSearchDonHangRequest;
import udpm.hn.server.core.customer.dto.response.CustomerDonHangDetailResponse;
import udpm.hn.server.core.customer.dto.response.CustomerDonHangResponse;
import udpm.hn.server.core.customer.dto.response.CustomerDonHangSanPhamResponse;
import udpm.hn.server.core.customer.repository.CustomerHoaDonRepository;
import udpm.hn.server.core.customer.service.CustomerHoaDonService;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichSuHoaDon;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.LichSuHoaDonRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerHoaDonServiceImpl implements CustomerHoaDonService {

    CustomerHoaDonRepository customerHoaDonRepository;
    LichSuHoaDonRepository lichSuHoaDonRepository;

    @Override
    public ResponseObject<?> getDonHangList(CustomerSearchDonHangRequest request, String email, String khachHangId) {
        int page = Math.max(1, request.getPage()) - 1;
        int size = request.getSize() > 0 ? request.getSize() : 10;
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "ngay_tao"));

        Page<CustomerDonHangResponse> result = customerHoaDonRepository.getDonHangByEmail(
                pageable,
                email,
                khachHangId,
                request.getMaHoaDon(),
                request.getTrangThaiHoaDon()
        );

        return new ResponseObject<>(PageableObject.of(result), HttpStatus.OK, "Lấy danh sách đơn hàng thành công");
    }

    private boolean isOwner(HoaDon hoaDon, String email, String khachHangId) {
        if (khachHangId != null && !khachHangId.isEmpty()
                && hoaDon.getKhachHang() != null
                && khachHangId.equals(hoaDon.getKhachHang().getId())) {
            return true;
        }
        return email != null && email.equals(hoaDon.getEmailKhachHang());
    }

    @Override
    public ResponseObject<?> getDonHangDetail(String id, String email, String khachHangId) {
        HoaDon hoaDon = customerHoaDonRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));

        if (!isOwner(hoaDon, email, khachHangId)) {
            throw new AppException(HttpStatus.FORBIDDEN, "Bạn không có quyền xem đơn hàng này");
        }

        List<CustomerDonHangSanPhamResponse> sanPhamList =
                customerHoaDonRepository.getSanPhamByHoaDonId(id);

        CustomerDonHangDetailResponse detail = new CustomerDonHangDetailResponse();
        detail.setId(hoaDon.getId());
        detail.setMaHoaDon(hoaDon.getMaHoaDon());
        detail.setHoVaTenKhachHang(hoaDon.getHoVaTenKhachHang());
        detail.setSoDienThoaiKhachHang(hoaDon.getSoDienThoaiKhachHang());
        detail.setEmailKhachHang(hoaDon.getEmailKhachHang());
        detail.setDiaChiKhachHang(hoaDon.getDiaChiKhachHang());
        detail.setGhiChu(hoaDon.getGhiChu());
        detail.setPhiVanChuyen(hoaDon.getPhiVanChuyen());
        detail.setTongTienTruocGiam(hoaDon.getTongTienTruocGiam());
        detail.setTongTienGiamGia(hoaDon.getTongTienGiamGia());
        detail.setTongTienSauGiam(hoaDon.getTongTienSauGiam());
        detail.setTrangThaiHoaDon(hoaDon.getTrangThaiHoaDon() != null ? hoaDon.getTrangThaiHoaDon().name() : null);
        detail.setMaPhieuGiamGia(hoaDon.getPhieuGiamGia() != null ? hoaDon.getPhieuGiamGia().getMaPhieuGiamGia() : null);
        detail.setNgayTao(hoaDon.getNgayTao());
        detail.setSanPhamList(sanPhamList);

        return new ResponseObject<>(detail, HttpStatus.OK, "Lấy chi tiết đơn hàng thành công");
    }

    @Override
    @Transactional
    public ResponseObject<?> huyDonHang(String id, String ghiChu, String email, String khachHangId) {
        HoaDon hoaDon = customerHoaDonRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));

        if (!isOwner(hoaDon, email, khachHangId)) {
            throw new AppException(HttpStatus.FORBIDDEN, "Bạn không có quyền thực hiện thao tác này");
        }

        if (hoaDon.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.CHO_XAC_NHAN) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Chỉ có thể hủy đơn hàng đang chờ xác nhận");
        }

        hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HUY);
        customerHoaDonRepository.save(hoaDon);

        LichSuHoaDon lichSu = new LichSuHoaDon();
        lichSu.setHoaDon(hoaDon);
        lichSu.setThoiGianHanhDong(LocalDateTime.now());
        lichSu.setHanhDong("Khách hàng hủy đơn");
        lichSu.setGhiChu(ghiChu != null ? ghiChu : "");
        lichSuHoaDonRepository.save(lichSu);

        return new ResponseObject<>(null, HttpStatus.OK, "Hủy đơn hàng thành công");
    }

    @Override
    public ResponseObject<?> getSoLuongTheoTrangThai(String email, String khachHangId) {
        List<Object[]> rows = customerHoaDonRepository.countByTrangThai(email, khachHangId);
        Map<String, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            String trangThai = row[0] != null ? row[0].toString() : "";
            Long soLuong = row[1] instanceof Number ? ((Number) row[1]).longValue() : 0L;
            result.put(trangThai, soLuong);
        }
        return new ResponseObject<>(result, HttpStatus.OK, "Lấy số lượng theo trạng thái thành công");
    }
}
