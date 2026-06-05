package udpm.hn.server.core.admin.banhang.service.impl;

import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.dto.request.AddSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ChonKhachHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.TangGiamSoLuongSanPhamRequest;
import udpm.hn.server.core.admin.banhang.dto.response.DanhSachHoaDonChoResponse;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaBanHangResponse;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaGoiYResponse;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaThichHopResponse;
import udpm.hn.server.core.admin.banhang.mapper.BanHangMapper;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.core.admin.banhang.service.BanHangService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityLoaiGiamGia;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.DiaChiRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.SanPhamChiTietRepository;
import udpm.hn.server.repository.GiaoCaRepository;
import udpm.hn.server.utils.Helper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BanHangServiceImpl implements BanHangService {
    ADBanHangRepository aDBanHangRepository;
    HoaDonChiTietRepository hoaDonChiTietRepository;
    BanHangMapper banHangMapper;
    SanPhamChiTietRepository sanPhamChiTietRepository;
    KhachHangRepository khachHangRepository;
    DiaChiRepository diaChiRepository;
    GiaoCaRepository giaoCaRepository;

    @Override
    public ResponseObject<?> taoHoaDonCho() {
        String currentUserId = udpm.hn.server.utils.Helper.getIdUser();
        java.util.Optional<udpm.hn.server.entity.GiaoCa> activeGiaoCa = giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(currentUserId, udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa.DANG_LAM);
        if (activeGiaoCa.isEmpty()) {
            throw new udpm.hn.server.exception.AppException(org.springframework.http.HttpStatus.BAD_REQUEST, "Vui lòng nhận ca trước khi tạo hóa đơn bán hàng!");
        }

        if (aDBanHangRepository.countByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE) >= 5) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Chỉ được tạo tối đa 5 hóa đơn chờ");
        }
        HoaDon hoaDon = new HoaDon();
        hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.TAO_MOI);
        hoaDon.setGiaoCa(activeGiaoCa.get());
        hoaDon.setNhanVien(activeGiaoCa.get().getNhanVien());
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
        if (hoaDon.getTrangThai().equals(EntityStatus.ACTIVE)) {
            hoaDon.setTrangThai(EntityStatus.INACTIVE);
            aDBanHangRepository.save(hoaDon);
        } else {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái để xóa hóa đơn ");
        }
        return new ResponseObject<>(null, HttpStatus.OK, "Xóa hóa đơn chờ thành công");
    }

    @Override
    public ResponseObject<?> chonSanPhamAddGioHang(SearchSanPhamBanHangRequest request) {
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        Pageable pageable = Helper.createPageable(request, "ngay_tao");
        return new ResponseObject<>(
                PageableObject.of(aDBanHangRepository.getAllChonSanPhamChoGioHang(pageable, request)),
                HttpStatus.OK,
                "Lấy thành công danh sách  sanr pham thành công");
    }

    @Override
    @Transactional
    public ResponseObject<?> themSanPhamVaoGioHang(String id, AddSanPhamGioHangRequest request) {
        Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn chờ ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        Optional<SanPhamChiTiet> sanPhamChiTietOptional = sanPhamChiTietRepository.findById(request.getSanPhamChiTietId());
        if (!sanPhamChiTietOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy spct ");

        }
        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietOptional.get();
        if (sanPhamChiTiet.getSoLuong() <= 0) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Sản phẩm trong kho đã hết");
        } else if (sanPhamChiTiet.getSoLuong() < request.getSoLuong()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Sản phẩm trong kho  không đủ");
        }
        Optional<HoaDonChiTiet> hoaDonChiTietOptional = hoaDonChiTietRepository.findByHoaDonAndSanPhamChiTiet(hoaDon, sanPhamChiTiet);
        if (!hoaDonChiTietOptional.isPresent()) {
            BigDecimal thanhTien = sanPhamChiTiet.getGiaBan()
                    .multiply(BigDecimal.valueOf(request.getSoLuong()));
            HoaDonChiTiet hoaDonChiTiet = new HoaDonChiTiet();
            hoaDonChiTiet.setHoaDon(hoaDon);
            hoaDonChiTiet.setSanPhamChiTiet(sanPhamChiTiet);
            hoaDonChiTiet.setSoLuong(request.getSoLuong());
            hoaDonChiTiet.setDonGia(sanPhamChiTiet.getGiaBan());
            hoaDonChiTiet.setThanhTien(thanhTien);
            sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() - request.getSoLuong());


            sanPhamChiTietRepository.save(sanPhamChiTiet);
            hoaDonChiTietRepository.save(hoaDonChiTiet);
            BigDecimal tongTienTruocGiam = aDBanHangRepository.sumAllTotalAmount(hoaDon);
            hoaDon.setTongTienTruocGiam(tongTienTruocGiam);
            aDBanHangRepository.save(hoaDon);
            return new ResponseObject<>(null, HttpStatus.OK, "Thêm sản phẩm vào giỏ hàng thành công ");
        } else {

            HoaDonChiTiet hoaDonChiTiet = hoaDonChiTietOptional.get();
            Long soLuongTong = hoaDonChiTiet.getSoLuong() + request.getSoLuong();
            hoaDonChiTiet.setSoLuong(soLuongTong);
            BigDecimal thanhTien = hoaDonChiTiet.getDonGia()
                    .multiply(BigDecimal.valueOf(soLuongTong));
            hoaDonChiTiet.setThanhTien(thanhTien);
            sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() - request.getSoLuong());

            sanPhamChiTietRepository.save(sanPhamChiTiet);
            hoaDonChiTietRepository.save(hoaDonChiTiet);
            BigDecimal tongTienTruocGiam = aDBanHangRepository.sumAllTotalAmount(hoaDon);
            hoaDon.setTongTienTruocGiam(tongTienTruocGiam);
            aDBanHangRepository.save(hoaDon);
            return new ResponseObject<>(null, HttpStatus.OK, "Thêm sản phẩm vào giỏ hàng thành công ");
        }


    }

    @Override
    public ResponseObject<?> getSanPhamGioHang(String id, SearchSanPhamGioHangRequest request) {
        Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn chờ ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        Pageable pageable = Helper.createPageable(request, "ngay_tao");

        return new ResponseObject<>(PageableObject.of(aDBanHangRepository.getDanhSachSanPhamGioHang(pageable, hoaDon.getId(), request)), HttpStatus.OK, "lay danh sach gio hang thanh cong");

    }

    @Override
    public ResponseObject<?> tangGiamSoLuongSanPham(String hoaDonChiTietId, TangGiamSoLuongSanPhamRequest request) {
        Optional<HoaDonChiTiet> hoaDonChiTietOptional = hoaDonChiTietRepository.findById(hoaDonChiTietId);
        if (!hoaDonChiTietOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn chờ ");

        }
        HoaDonChiTiet hoaDonChiTiet = hoaDonChiTietOptional.get();
        Optional<SanPhamChiTiet> sanPhamChiTietOptional = sanPhamChiTietRepository.findById(hoaDonChiTiet.getSanPhamChiTiet().getId());
        if (!sanPhamChiTietOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy san pham chi tiet ");

        }
        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietOptional.get();
        if (request.getIsManualEdit()) {

            Long oldSoLuong = hoaDonChiTiet.getSoLuong();
            Long newSoLuong = request.getSoLuong();
            Long diff = newSoLuong - oldSoLuong;
            if (sanPhamChiTiet.getSoLuong() - diff < 0) {
                return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Số lượng trong kho không đủ");
            }
            hoaDonChiTiet.setSoLuong(request.getSoLuong());
            sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() - diff);
            hoaDonChiTiet.setThanhTien(
                    hoaDonChiTiet
                            .getThanhTien()
                            .add(hoaDonChiTiet.getDonGia().multiply(BigDecimal.valueOf(diff))));

        } else {
            if (request.getAddOrSub()) {
                if (sanPhamChiTiet.getSoLuong() < 1) {
                    return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Số lượng trong kho không đủ");
                }
                hoaDonChiTiet.setSoLuong(hoaDonChiTiet.getSoLuong() + 1);
                hoaDonChiTiet.setThanhTien(
                        hoaDonChiTiet
                                .getThanhTien()
                                .add(hoaDonChiTiet.getDonGia().multiply(BigDecimal.valueOf(1))));
                sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() - 1);
            } else {
                hoaDonChiTiet.setSoLuong(hoaDonChiTiet.getSoLuong() - 1);
                hoaDonChiTiet.setThanhTien(
                        hoaDonChiTiet
                                .getThanhTien()
                                .subtract(hoaDonChiTiet.getDonGia().multiply(BigDecimal.valueOf(1))));
                sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() + 1);
            }
        }
        sanPhamChiTietRepository.save(sanPhamChiTiet);
        hoaDonChiTietRepository.save(hoaDonChiTiet);
        BigDecimal tongTienTruocGiam = aDBanHangRepository.sumAllTotalAmount(hoaDonChiTiet.getHoaDon());
        HoaDon hoaDon = hoaDonChiTiet.getHoaDon();
        hoaDon.setTongTienTruocGiam(tongTienTruocGiam);
        aDBanHangRepository.save(hoaDon);
        Map<String, Long> data = new HashMap<>();
        data.put("soLuongKho", sanPhamChiTiet.getSoLuong());
        return new ResponseObject<>(data, HttpStatus.OK, "Cập nhật thành công");
    }

    @Override
    @Transactional
    public ResponseObject<?> xoaSanPhamGioHang(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Danh sách id trống");
        }

        List<HoaDonChiTiet> hoaDonChiTietList = hoaDonChiTietRepository.findAllById(ids);

        if (hoaDonChiTietList.isEmpty()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ trong hóa đơn");
        }

        Map<SanPhamChiTiet, Long> mapSoLuong = new HashMap<>();
        HoaDon hoaDon = null;
        for (HoaDonChiTiet x : hoaDonChiTietList) {
            SanPhamChiTiet sanPhamChiTiet = x.getSanPhamChiTiet();
            hoaDon = x.getHoaDon();
            mapSoLuong.put(sanPhamChiTiet, mapSoLuong.getOrDefault(sanPhamChiTiet, 0L) + x.getSoLuong());
        }

        for (Map.Entry<SanPhamChiTiet, Long> entry : mapSoLuong.entrySet()) {
            SanPhamChiTiet spct = entry.getKey();
            spct.setSoLuong(spct.getSoLuong() + entry.getValue());
        }
        sanPhamChiTietRepository.saveAll(mapSoLuong.keySet());
        hoaDonChiTietRepository.deleteAll(hoaDonChiTietList);
        BigDecimal tongTien = aDBanHangRepository.sumAllTotalAmount(hoaDon);
            hoaDon.setTongTienTruocGiam(tongTien);
            aDBanHangRepository.save(hoaDon);
        return new ResponseObject<>(null, HttpStatus.OK, "Xóa gior hangf thành công");
    }

    @Override
    public ResponseObject<?> defaultKhachVangLai(String hoaDonId) {
        Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(hoaDonId);
        if (!hoaDonOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn  ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        hoaDon.setKhachHang(null);
        hoaDon.setHoVaTenKhachHang("Khách vãng lai");
        hoaDon.setSoDienThoaiKhachHang("Không rõ");
        hoaDon.setDiaChiKhachHang(null);
        hoaDon.setEmailKhachHang(null);
        aDBanHangRepository.save(hoaDon);
        return new ResponseObject<>(null, HttpStatus.OK, "Default khách hàng vãng lai thành công");
    }

    @Override
    public ResponseObject<?> chonKhachHang(String hoaDonId, ChonKhachHangRequest request) {
        Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(hoaDonId);
        if (!hoaDonOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        Optional<KhachHang> khachHangOptional = khachHangRepository.findById(request.getKhachHangId());
        if (!hoaDonOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng ");

        }
        KhachHang khachHang = khachHangOptional.get();
        hoaDon.setKhachHang(khachHang);
        if (request.getLoaiHoaDon().equals(EntityLoaiHoaDon.TAI_QUAY)) {
            hoaDon.setHoVaTenKhachHang(khachHang.getHoVaTen());
            hoaDon.setSoDienThoaiKhachHang(khachHang.getSoDienThoai());
            hoaDon.setDiaChiKhachHang(null);
            hoaDon.setEmailKhachHang(null);
            aDBanHangRepository.save(hoaDon);
        } else if (request.getLoaiHoaDon().equals(EntityLoaiHoaDon.GIAO_HANG)) {
            Optional<DiaChi> diaChiOptional = diaChiRepository.findByKhachHangAndDiaChiMacDinh(khachHang, true);
            if (diaChiOptional.isPresent()) {
                DiaChi diaChi = diaChiOptional.get();
                hoaDon.setDiaChiKhachHang(diaChi.getDiaChiChiTiet() + ", " + diaChi.getPhuongXa() + ", " + diaChi.getTinhThanh());
            } else {
                hoaDon.setDiaChiKhachHang(null);
            }
            hoaDon.setHoVaTenKhachHang(khachHang.getHoVaTen());
            hoaDon.setSoDienThoaiKhachHang(khachHang.getSoDienThoai());
            hoaDon.setEmailKhachHang(khachHang.getEmail());
            aDBanHangRepository.save(hoaDon);
        }

        return new ResponseObject<>(banHangMapper.hoaDonToChonKhachHangResponse(hoaDon), HttpStatus.OK, "Chọn khách hàng thành công");
    }

    @Override
    public ResponseObject<?> goiYPhieuGiamGia(String hoaDonId) {
        Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(hoaDonId);
        if (!hoaDonOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        BigDecimal tongTien = hoaDon.getTongTienTruocGiam();
        LocalDateTime thoiGian = LocalDateTime.now();


        PhieuGiamGiaThichHopResponse totNhat = aDBanHangRepository.findPhieuHopLe(tongTien, thoiGian)
                .stream()
                .max(Comparator.comparing(pgg -> {
                    if (pgg.getLoaiGiamGia() == EntityLoaiGiamGia.TIEM) {
                        return pgg.getGiaTriGiam();
                    }
                    if (pgg.getLoaiGiamGia() == EntityLoaiGiamGia.PHAN_TRAM) {
                        BigDecimal tienGiam = tongTien
                                .multiply(pgg.getGiaTriGiam())
                                .divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN);
                        return pgg.getGiamToiDa() != null
                                ? tienGiam.min(pgg.getGiamToiDa())
                                : tienGiam;
                    }
                    return BigDecimal.ZERO;
                }))
                .orElse(null);
        List<PhieuGiamGiaGoiYResponse> goiY = aDBanHangRepository.findPhieuGoiY(tongTien, thoiGian)
                .stream()
                .map(pgg -> {
                    PhieuGiamGiaGoiYResponse res = new PhieuGiamGiaGoiYResponse();
                    res.setId(pgg.getId());
                    res.setMaPhieuGiamGia(pgg.getMaPhieuGiamGia());
                    res.setTenPhieuGiamGia(pgg.getTenPhieuGiamGia());
                    res.setLoaiGiamGia(pgg.getLoaiGiamGia());
                    res.setDoiTuongApDung(pgg.getDoiTuongApDung());
                    res.setGiaTriGiam(pgg.getGiaTriGiam());
                    res.setGiamToiDa(pgg.getGiamToiDa());
                    res.setGiaTriGiamToiThieu(pgg.getGiaTriGiamToiThieu());
                    res.setSoLuong(pgg.getSoLuong());
                    res.setThoiGianKetThuc(pgg.getThoiGianKetThuc());
                    res.setTrangThaiPhieuGiamGia(pgg.getTrangThaiPhieuGiamGia());
                    res.setGoiYMuaThem(pgg.getGiaTriGiamToiThieu().subtract(tongTien));
                    return res;
                })
                .collect(Collectors.toList());

        return new ResponseObject<>(new PhieuGiamGiaBanHangResponse(totNhat, goiY), HttpStatus.OK, "Lấy phiếu giảm giá thành công");
    }

    @Override
    public ResponseObject<?> getAllPTTT() {
        return new ResponseObject<>(aDBanHangRepository.getAllPTTT(),HttpStatus.OK,"Lấy PTTT thành công");
    }
}
