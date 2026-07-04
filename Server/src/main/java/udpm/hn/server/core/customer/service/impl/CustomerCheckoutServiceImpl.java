package udpm.hn.server.core.customer.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerCheckoutRequest;
import udpm.hn.server.core.customer.dto.response.CustomerCheckoutResponse;
import udpm.hn.server.core.customer.repository.CustomerVoucherRepository;
import udpm.hn.server.core.customer.service.CustomerCheckoutService;
import udpm.hn.server.entity.*;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.*;
import udpm.hn.server.infrastructure.vnpay.service.VNPayService;
import udpm.hn.server.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerCheckoutServiceImpl implements CustomerCheckoutService {

    SanPhamChiTietRepository sanPhamChiTietRepository;
    HoaDonRepository hoaDonRepository;
    HoaDonChiTietRepository hoaDonChiTietRepository;
    HinhThucThanhToanRepository hinhThucThanhToanRepository;
    PhuongThucThanhToanRepository phuongThucThanhToanRepository;
    LichSuHoaDonRepository lichSuHoaDonRepository;
    CustomerVoucherRepository customerVoucherRepository;
    ChiTietDotGiamGiaRepository chiTietDotGiamGiaRepository;
    VNPayService vnPayService;
    udpm.hn.server.repository.KhachHangRepository khachHangRepository;

    @Override
    @Transactional
    public ResponseObject<CustomerCheckoutResponse> checkout(CustomerCheckoutRequest request, HttpServletRequest servletRequest) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Giỏ hàng trống!");
        }

        // 1. Tạo thực thể hóa đơn
        HoaDon hoaDon = new HoaDon();
        hoaDon.setLoaiHoaDon(EntityLoaiHoaDon.TRUC_TUYEN);
        hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.CHO_XAC_NHAN);
        hoaDon.setHoVaTenKhachHang(request.getHoVaTen());

        // Link với KhachHang nếu user đang đăng nhập
        try {
            udpm.hn.server.infrastructure.security.user.UserPrincipal up =
                (udpm.hn.server.infrastructure.security.user.UserPrincipal)
                org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            if (up != null && up.getId() != null) {
                khachHangRepository.findById(up.getId()).ifPresent(hoaDon::setKhachHang);
            }
        } catch (Exception ignored) {}
        hoaDon.setSoDienThoaiKhachHang(request.getSoDienThoai());
        hoaDon.setEmailKhachHang(request.getEmail());
        hoaDon.setGhiChu(request.getGhiChu());
        hoaDon.setPhiVanChuyen(request.getPhiVanChuyen() != null ? request.getPhiVanChuyen() : BigDecimal.ZERO);

        // Thiết lập chuỗi địa chỉ
        String fullAddress = request.getDiaChiChiTiet() + ", " 
                + request.getPhuongXa() + ", " 
                + request.getQuanHuyen() + ", " 
                + request.getTinhThanh();
        hoaDon.setDiaChiKhachHang(fullAddress);

        // 2. Tính tiền các sản phẩm chi tiết
        BigDecimal totalAmountBeforeDiscount = BigDecimal.ZERO;
        List<HoaDonChiTiet> hoaDonChiTiets = new ArrayList<>();
        Map<SanPhamChiTiet, Long> stockUpdates = new HashMap<>();

        for (CustomerCheckoutRequest.Item itemReq : request.getItems()) {
            SanPhamChiTiet spct = sanPhamChiTietRepository.findById(itemReq.getProductDetailId())
                    .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm chi tiết: " + itemReq.getProductDetailId()));

            if (spct.getSoLuong() < itemReq.getQuantity()) {
                throw new AppException(HttpStatus.BAD_REQUEST, "Sản phẩm " + spct.getSanPham().getTenSanPham() + " không đủ số lượng trong kho!");
            }

            // Tính đơn giá sau giảm (nếu có đợt giảm giá đang áp dụng)
            List<ChiTietDotGiamGia> dsGiamGia = chiTietDotGiamGiaRepository
                    .findAllByDotGiamGia_TrangThaiDotGiamGiaAndSanPhamChiTiet(
                            EntityTrangThaiDotGiamGia.ONGOING, spct);

            BigDecimal donGia = (dsGiamGia.isEmpty()
                    ? spct.getGiaBan()
                    : dsGiamGia.stream()
                    .map(ChiTietDotGiamGia::getGiaSauGiam)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(dsGiamGia.size()), 0, RoundingMode.HALF_UP)
            ).setScale(2, RoundingMode.HALF_UP);

            BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmountBeforeDiscount = totalAmountBeforeDiscount.add(thanhTien);

            HoaDonChiTiet hdct = new HoaDonChiTiet();
            hdct.setHoaDon(hoaDon);
            hdct.setSanPhamChiTiet(spct);
            hdct.setSoLuong(itemReq.getQuantity());
            hdct.setDonGia(donGia);
            hdct.setGiaBanTruocGiam(spct.getGiaBan());
            hdct.setThanhTien(thanhTien);

            hoaDonChiTiets.add(hdct);

            // Lưu thông tin trừ kho
            stockUpdates.put(spct, spct.getSoLuong() - itemReq.getQuantity());
        }

        hoaDon.setTongTienTruocGiam(totalAmountBeforeDiscount);

        // 3. Xử lý Voucher giảm giá
        BigDecimal voucherDiscountAmount = BigDecimal.ZERO;
        if (request.getPhieuGiamGiaId() != null && !request.getPhieuGiamGiaId().isEmpty()) {
            PhieuGiamGia pgg = customerVoucherRepository.findById(request.getPhieuGiamGiaId())
                    .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu giảm giá!"));

            if (EntityStatus.INACTIVE.equals(pgg.getTrangThai()) || pgg.getTrangThaiPhieuGiamGia() != EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG) {
                throw new AppException(HttpStatus.BAD_GATEWAY, "Phiếu giảm giá đã kết thúc hoặc không còn hiệu lực!");
            }
            if (pgg.getSoLuong() != null && pgg.getSoLuong() <= 0) {
                throw new AppException(HttpStatus.BAD_REQUEST, "Phiếu giảm giá đã hết số lượng sử dụng!");
            }
            if (totalAmountBeforeDiscount.compareTo(pgg.getGiaTriGiamToiThieu()) < 0) {
                throw new AppException(HttpStatus.BAD_REQUEST, "Đơn hàng chưa đạt giá trị tối thiểu để áp dụng phiếu giảm giá!");
            }

            // Tính số tiền được giảm
            if (EntityLoaiGiamGia.PHAN_TRAM.equals(pgg.getLoaiGiamGia())) {
                BigDecimal discount = totalAmountBeforeDiscount.multiply(pgg.getGiaTriGiam()).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
                if (pgg.getGiamToiDa() != null && discount.compareTo(pgg.getGiamToiDa()) > 0) {
                    voucherDiscountAmount = pgg.getGiamToiDa();
                } else {
                    voucherDiscountAmount = discount;
                }
            } else {
                voucherDiscountAmount = pgg.getGiaTriGiam();
            }

            // Giới hạn giảm giá không vượt quá tổng tiền trước giảm
            if (voucherDiscountAmount.compareTo(totalAmountBeforeDiscount) > 0) {
                voucherDiscountAmount = totalAmountBeforeDiscount;
            }

            hoaDon.setPhieuGiamGia(pgg);
            hoaDon.setTongTienGiamGia(voucherDiscountAmount);

            // Cập nhật số lượng voucher
            if (pgg.getSoLuong() != null) {
                pgg.setSoLuong(pgg.getSoLuong() - 1);
            }
            pgg.setSoLuongSuDung(pgg.getSoLuongSuDung() + 1);
            customerVoucherRepository.save(pgg);
        } else {
            hoaDon.setTongTienGiamGia(BigDecimal.ZERO);
        }

        // Tính tiền sau giảm và tổng thanh toán (bao gồm phí vận chuyển)
        BigDecimal totalAmountAfterDiscount = totalAmountBeforeDiscount.subtract(voucherDiscountAmount);
        hoaDon.setTongTienSauGiam(totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen()));

        // Lưu Hóa Đơn và các Chi Tiết
        hoaDonRepository.save(hoaDon);
        hoaDonChiTietRepository.saveAll(hoaDonChiTiets);

        // Thực hiện trừ kho sản phẩm
        for (Map.Entry<SanPhamChiTiet, Long> entry : stockUpdates.entrySet()) {
            SanPhamChiTiet spct = entry.getKey();
            spct.setSoLuong(entry.getValue());
            sanPhamChiTietRepository.save(spct);
        }

        // 4. Lưu Lịch sử hoá đơn
        LichSuHoaDon lichSu = new LichSuHoaDon();
        lichSu.setHoaDon(hoaDon);
        lichSu.setThoiGianHanhDong(LocalDateTime.now());
        lichSu.setHanhDong("Đặt hàng trực tuyến thành công");
        lichSu.setTenNguoiThucHien(request.getHoVaTen());
        lichSu.setLoaiNguoiThucHien(udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien.KHACH_HANG);
        lichSuHoaDonRepository.save(lichSu);

        // 5. Xử lý phương thức thanh toán
        String paymentUrl = "";
        String method = request.getPaymentMethod();
        if ("VNPAY".equalsIgnoreCase(method)) {
            // Lấy hoặc tạo PTTT VNPay
            PhuongThucThanhToan pttt = phuongThucThanhToanRepository.findByTenPhuongThucContainingIgnoreCase("VNPAY")
                    .stream().findFirst().orElseGet(() -> {
                        PhuongThucThanhToan newPttt = new PhuongThucThanhToan();
                        newPttt.setTenPhuongThuc("VNPAY");
                        newPttt.setAnhDaiDien("");
                        return phuongThucThanhToanRepository.save(newPttt);
                    });

            HinhThucThanhToan httt = new HinhThucThanhToan();
            httt.setPhuongThucThanhToan(pttt);
            httt.setThoiGianThanhToan(LocalDateTime.now());
            httt.setSoTien(totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen()));
            httt.setHoaDon(hoaDon);
            httt.setHinhThucThucTe(EntityHinhThucThucTe.CHUYEN_KHOAN);
            httt.setTrangThaiThanhToan(EntityTrangThaiThanhToan.PENDING);
            hinhThucThanhToanRepository.save(httt);

            // Tạo VNPay Payment URL
            // txnRef sẽ là ID hoá đơn để mapping khi callback về
            long amountInLong = totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen()).longValue();
            paymentUrl = vnPayService.createPaymentUrl(
                    amountInLong,
                    "Thanh toan don hang " + hoaDon.getMaHoaDon(),
                    hoaDon.getId(),
                    "NCB",
                    "vn",
                    servletRequest
            );
        } else {
            // COD hoặc phương thức mặc định khác
            PhuongThucThanhToan pttt = phuongThucThanhToanRepository.findByTenPhuongThucContainingIgnoreCase("COD")
                    .stream().findFirst().orElseGet(() -> {
                        PhuongThucThanhToan newPttt = new PhuongThucThanhToan();
                        newPttt.setTenPhuongThuc("COD");
                        newPttt.setAnhDaiDien("");
                        return phuongThucThanhToanRepository.save(newPttt);
                    });

            HinhThucThanhToan httt = new HinhThucThanhToan();
            httt.setPhuongThucThanhToan(pttt);
            httt.setThoiGianThanhToan(LocalDateTime.now());
            httt.setSoTien(totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen()));
            httt.setHoaDon(hoaDon);
            httt.setHinhThucThucTe(EntityHinhThucThucTe.TIEN_MAT);
            httt.setTrangThaiThanhToan(EntityTrangThaiThanhToan.SUCCESS);
            hinhThucThanhToanRepository.save(httt);
        }

        CustomerCheckoutResponse response = new CustomerCheckoutResponse(
                hoaDon.getId(),
                hoaDon.getMaHoaDon(),
                paymentUrl,
                totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen())
        );

        return new ResponseObject<>(response, HttpStatus.OK, "Đặt hàng thành công!");
    }

    @Override
    public ResponseObject<List<PhieuGiamGia>> getActiveVouchers() {
        LocalDateTime now = LocalDateTime.now();
        List<PhieuGiamGia> list = new ArrayList<>(customerVoucherRepository.findActivePublicVouchers(now));
        try {
            udpm.hn.server.infrastructure.security.user.UserPrincipal up =
                (udpm.hn.server.infrastructure.security.user.UserPrincipal)
                org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            boolean isCustomer = up.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals(udpm.hn.server.infrastructure.constant.Role.CUSTOMER.name()));
            if (isCustomer && up.getId() != null) {
                list.addAll(customerVoucherRepository.findActivePersonalVouchers(now, up.getId()));
            }
        } catch (Exception ignored) {}
        list.sort(java.util.Comparator.comparing(PhieuGiamGia::getGiaTriGiamToiThieu));
        return new ResponseObject<>(list, HttpStatus.OK, "Lấy danh sách mã giảm giá thành công!");
    }
}
