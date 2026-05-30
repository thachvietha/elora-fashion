package udpm.hn.server.core.admin.hoadon.service.impl;

import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.hoadon.dto.request.ChuyenTrangThaiHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SanPhamHoaDonChiTietRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonSoLuongRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonXuatExcelRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchLichSuHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.response.HoaDonDetailResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.InThongTinHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.ThongTinSanPhamInHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.XuatExcelHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.mapper.HoaDonMapper;
import udpm.hn.server.core.admin.hoadon.repository.ADHoaDonRepository;
import udpm.hn.server.core.admin.hoadon.service.HoaDonService;
import udpm.hn.server.core.admin.khachhang.dto.response.ADKhachHangResponse;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.HinhThucThanhToan;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.LichSuHoaDon;
import udpm.hn.server.entity.PhieuGiamGia;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityDaHoanPhi;
import udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.pdf.PdfExportService;
import udpm.hn.server.repository.HinhThucThanhToanRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.KichThuocRepository;
import udpm.hn.server.repository.LichSuHoaDonRepository;
import udpm.hn.server.repository.MauSacRepository;
import udpm.hn.server.repository.PhieuGiamGiaKhachHangRepository;
import udpm.hn.server.repository.SanPhamChiTietRepository;
import udpm.hn.server.utils.Helper;
import static udpm.hn.server.utils.Helper.createColorStyle;
import static udpm.hn.server.utils.Helper.setBorders;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HoaDonServiceImpl implements HoaDonService {

    ADHoaDonRepository aDHoaDonRepository;
    HoaDonMapper hoaDonMapper;
    HinhThucThanhToanRepository hinhThucThanhToanRepository;
    LichSuHoaDonRepository lichSuHoaDonRepository;
    MauSacRepository mauSacRepository;
    KichThuocRepository kichThuocRepository;
    PdfExportService pdfExportService;
    HoaDonChiTietRepository hoaDonChiTietRepository;
    SanPhamChiTietRepository sanPhamChiTietRepository;

    @Override
    public ResponseObject<?> getAllHoaDon(SearchHoaDonRequest request) {
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        Pageable pageable = Helper.createPageable(request, "ngay_tao");
        return new ResponseObject<>(
                PageableObject.of(aDHoaDonRepository.getAllHoaDon(pageable, request)),
                HttpStatus.OK,
                "Lấy thành công danh sách hóa đơn thành công");
    }

    @Override
    public ResponseObject<byte[]> xuatExcelHoaDon(SearchHoaDonXuatExcelRequest request) {
        try {
            List<XuatExcelHoaDonResponse> list = aDHoaDonRepository.xuatExcelHoaDon(request);

            XSSFWorkbook workbook = new XSSFWorkbook();
            XSSFSheet sheet = workbook.createSheet("Danh sách hóa đơn");

            // ================= STYLE CƠ BẢN =================
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(169, 130, 72), null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setBorders(headerStyle);
            CellStyle centerStyle = workbook.createCellStyle();
            centerStyle.setAlignment(HorizontalAlignment.CENTER);
            centerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorders(centerStyle);

            // ================= DÙNG CHUNG ĐỂ TẠO STYLE MÀU SẮC =================
            // Định nghĩa hàm phụ tạo nhanh Style màu ngay trong hàm hoặc khai báo tường
            // minh

            // --- LOẠI ĐƠN STYLES ---
            CellStyle styleTaiQuay = createColorStyle(workbook, new java.awt.Color(241, 245, 249),
                    new java.awt.Color(71, 85, 105));
            CellStyle styleTrucTuyen = createColorStyle(workbook, new java.awt.Color(243, 232, 255),
                    new java.awt.Color(124, 58, 237));
            CellStyle styleGiaoHang = createColorStyle(workbook, new java.awt.Color(224, 231, 255),
                    new java.awt.Color(79, 70, 229));

            // --- TRẠNG THÁI STYLES ---
            CellStyle styleChoXacNhan = createColorStyle(workbook, new java.awt.Color(254, 243, 199),
                    new java.awt.Color(217, 119, 6));
            CellStyle styleDaXacNhan = createColorStyle(workbook, new java.awt.Color(224, 231, 255),
                    new java.awt.Color(79, 70, 229));
            CellStyle styleChoGiaoHang = createColorStyle(workbook, new java.awt.Color(254, 215, 170),
                    new java.awt.Color(234, 88, 12));
            CellStyle styleDangGiao = createColorStyle(workbook, new java.awt.Color(224, 242, 254),
                    new java.awt.Color(2, 132, 199));
            CellStyle styleDaGiao = createColorStyle(workbook, new java.awt.Color(220, 252, 231),
                    new java.awt.Color(22, 163, 74));
            CellStyle styleDaHoanThanh = createColorStyle(workbook, new java.awt.Color(204, 251, 241),
                    new java.awt.Color(13, 148, 136));
            CellStyle styleDaHuy = createColorStyle(workbook, new java.awt.Color(254, 226, 226),
                    new java.awt.Color(220, 38, 38));
            CellStyle styleYeuCauHuy = createColorStyle(workbook, new java.awt.Color(255, 237, 213),
                    new java.awt.Color(234, 88, 12));
            CellStyle styleDaHoanTien = createColorStyle(workbook, new java.awt.Color(243, 232, 255),
                    new java.awt.Color(124, 58, 237));
            CellStyle styleDefaultTrangThai = createColorStyle(workbook, new java.awt.Color(243, 244, 246),
                    new java.awt.Color(55, 65, 81));

            // ================= TITLE =================
            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(35);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("DANH SÁCH HÓA ĐƠN");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 8)); // Đổi thành 8 vì có 9 cột (0-8)

            // ================= HEADER =================
            String[] headers = {
                    "STT", "Mã hóa đơn", "Tên nhân viên", "Tên khách hàng", "SĐT khách hàng", "Tổng tiền", "Loại đơn",
                    "Ngày tạo", "Trạng thái"
            };

            Row headerRow = sheet.createRow(1);
            headerRow.setHeightInPoints(25);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            sheet.createFreezePane(0, 2);

            // Đặt độ rộng các cột phù hợp
            sheet.setColumnWidth(0, 8 * 256); // STT
            sheet.setColumnWidth(1, 18 * 256); // Mã HD
            sheet.setColumnWidth(2, 22 * 256); // Tên NV
            sheet.setColumnWidth(3, 22 * 256); // Tên KH
            sheet.setColumnWidth(4, 16 * 256); // SĐT KH
            sheet.setColumnWidth(5, 18 * 256); // Tổng tiền
            sheet.setColumnWidth(6, 18 * 256); // Loại đơn
            sheet.setColumnWidth(7, 20 * 256); // Ngày tạo
            sheet.setColumnWidth(8, 20 * 256); // Trạng thái

            int rowIndex = 2;
            int stt = 1;

            for (XuatExcelHoaDonResponse obj : list) {
                Row row = sheet.createRow(rowIndex);
                row.setHeightInPoints(28); // Đơn hàng chữ ngắn đặt tầm 28pt là đẹp dữ dội rồi

                // Khởi tạo các ô và gán viền mặc định
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = row.createCell(i);
                    cell.setCellStyle(centerStyle);
                }

                // 0. STT
                row.getCell(0).setCellValue(stt++);

                // 1. Mã hóa đơn
                row.getCell(1).setCellValue(obj.getMaHoaDon() != null ? obj.getMaHoaDon() : "");

                // 2. Tên nhân viên
                row.getCell(2).setCellValue(obj.getHoVaTen() != null ? obj.getHoVaTen() : "");

                // 3. Tên khách hàng
                row.getCell(3).setCellValue(obj.getHoVaTenKhachHang() != null ? obj.getHoVaTenKhachHang() : "");

                // 4. SĐT khách hàng
                row.getCell(4).setCellValue(obj.getSoDienThoaiKhachHang() != null ? obj.getSoDienThoaiKhachHang() : "");

                // 5. Tổng tiền (Format số hoặc chuỗi, khuyến nghị truyền số nếu có)
                if (obj.getTongTienSauGiam() != null) {
                    row.getCell(5).setCellValue(obj.getTongTienSauGiam().doubleValue());
                    // Thêm định dạng tiền tệ nếu muốn: e.g. #,##0 VNĐ
                } else {
                    row.getCell(5).setCellValue(0);
                }

                // 6. Loại đơn + ĐỔ MÀU NỀN
                String loaiHD = obj.getLoaiHoaDon();
                Cell cellLoaiDon = row.getCell(6);
                if ("TAI_QUAY".equalsIgnoreCase(loaiHD)) {
                    cellLoaiDon.setCellValue("Tại quầy");
                    cellLoaiDon.setCellStyle(styleTaiQuay);
                } else if ("TRUC_TUYEN".equalsIgnoreCase(loaiHD)) {
                    cellLoaiDon.setCellValue("Trực tuyến");
                    cellLoaiDon.setCellStyle(styleTrucTuyen);
                } else if ("GIAO_HANG".equalsIgnoreCase(loaiHD)) {
                    cellLoaiDon.setCellValue("Giao hàng");
                    cellLoaiDon.setCellStyle(styleGiaoHang);
                } else {
                    cellLoaiDon.setCellValue(loaiHD != null ? loaiHD : "");
                }

                // 7. Ngày tạo
                if (obj.getNgayTao() != null) {
                    // 1. Chuyển số Long (milliseconds) thành Instant
                    java.time.Instant instant = java.time.Instant.ofEpochMilli(obj.getNgayTao());

                    // 2. Chuyển Instant thành LocalDateTime dựa theo múi giờ hệ thống/Việt Nam
                    java.time.LocalDateTime ngayTaoDt = java.time.LocalDateTime.ofInstant(instant,
                            java.time.ZoneId.systemDefault());

                    // 3. Format và ghi vào ô Excel
                    row.getCell(7).setCellValue(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss").format(ngayTaoDt));
                }
                // 8. Trạng thái + ĐỔ MÀU NỀN
                String trangThai = obj.getTrangThaiHoaDon();
                Cell cellTrangThai = row.getCell(8);

                if (trangThai == null) {
                    cellTrangThai.setCellValue("");
                } else {
                    switch (trangThai) {
                        case "CHO_XAC_NHAN":
                            cellTrangThai.setCellValue("Chờ xác nhận");
                            cellTrangThai.setCellStyle(styleChoXacNhan);
                            break;
                        case "DA_XAC_NHAN":
                            cellTrangThai.setCellValue("Đã xác nhận");
                            cellTrangThai.setCellStyle(styleDaXacNhan);
                            break;
                        case "CHO_GIAO_HANG":
                            cellTrangThai.setCellValue("Chờ giao hàng");
                            cellTrangThai.setCellStyle(styleChoGiaoHang);
                            break;
                        case "DANG_GIAO_HANG":
                            cellTrangThai.setCellValue("Đang giao hàng");
                            cellTrangThai.setCellStyle(styleDangGiao);
                            break;
                        case "DA_GIAO_HANG":
                            cellTrangThai.setCellValue("Đã giao hàng");
                            cellTrangThai.setCellStyle(styleDaGiao);
                            break;
                        case "DA_HOAN_THANH":
                            cellTrangThai.setCellValue("Đã hoàn thành");
                            cellTrangThai.setCellStyle(styleDaHoanThanh);
                            break;
                        case "DA_HUY":
                            cellTrangThai.setCellValue("Đã hủy");
                            cellTrangThai.setCellStyle(styleDaHuy);
                            break;
                        case "YEU_CAU_HUY":
                            cellTrangThai.setCellValue("Yêu cầu hủy");
                            cellTrangThai.setCellStyle(styleYeuCauHuy);
                            break;
                        case "DA_HOAN_TIEN":
                            cellTrangThai.setCellValue("Đã hoàn tiền");
                            cellTrangThai.setCellStyle(styleDaHoanTien);
                            break;
                        default:
                            cellTrangThai.setCellValue(trangThai);
                            cellTrangThai.setCellStyle(styleDefaultTrangThai);
                            break;
                    }
                }

                rowIndex++;
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            workbook.close();

            return ResponseObject.successForward(out.toByteArray(), "Xuất Excel thành công");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseObject.errorForward("Xuất Excel thất bại", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public ResponseObject<?> getHoaDonDetail(String id) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
        }
        HoaDon hoaDon = hoaDonOptional.get();
        HoaDonDetailResponse response = hoaDonMapper.hoaDonToHoaDonDetailResponse(hoaDon);
        List<LocalDateTime> dsThoiGian = lichSuHoaDonRepository.findThoiGianByHoaDon(hoaDon);
        response.setThoiGianHanhDong(dsThoiGian);
        return new ResponseObject<>(response, HttpStatus.OK, "Lấy hóa đơn chi tiết thành công");
    }

    @Override
    public ResponseObject<?> getLichSuThanhToanHoaDonDetail(String id) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        Optional<List<HinhThucThanhToan>> hinhThucThanhToanOptional = hinhThucThanhToanRepository.findAllByHoaDon(hoaDon);
        if (!hinhThucThanhToanOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Không tìm thấy httt ");

        }
        List<HinhThucThanhToan> hinhThucThanhToans = hinhThucThanhToanOptional.get();
        return new ResponseObject<>(hoaDonMapper.hinhThucThanhToanToLichSuThanhToanHoaDonResponse(hinhThucThanhToans), HttpStatus.OK, "Lấy hóa đơn chi tiết thành công");

    }

    @Override
    public ResponseObject<?> getHoaDonSanPham(String id, SanPhamHoaDonChiTietRequest request) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        Pageable pageable = Helper.createPageable(request, "ngay_tao");
        return new ResponseObject<>(
                PageableObject.of(aDHoaDonRepository.getSanPhamCtHoaDon(pageable, request, hoaDon.getId())),
                HttpStatus.OK,
                "Lấy thành công danh sách sản phẩm hóa đơn chi tiết thành công");
    }

    @Override
    public ResponseObject<?> getLichSuThaoTacHoaDon(String id, SearchLichSuHoaDonRequest request) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Không tìm thấy hóa đơn ");
        }
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        Pageable pageable = Helper.createPageable(request, "ngay_tao");
        return new ResponseObject<>(
                PageableObject.of(aDHoaDonRepository.getLichSuThaoTacHoaDon(pageable, request, hoaDonOptional.get().getId())),
                HttpStatus.OK,
                "Lấy thành công danh sách lịch sử hóa đơn thành công");

    }

    @Override
    public ResponseObject<?> getAllMauSacCombobox() {
        return new ResponseObject<>(hoaDonMapper.mauSacToThuocTinhComboboxResponse(mauSacRepository.findAll()), HttpStatus.OK, "Lấy danh sách màu sắc thành công");
    }

    @Override
    public ResponseObject<?> getAllKichCoCombobox() {
        return new ResponseObject<>(hoaDonMapper.kichCoToThuocTinhComboboxResponse(kichThuocRepository.findAll()), HttpStatus.OK, "Lấy danh sách kich cỡ thành công");

    }

    @Override
    public ResponseObject<?> inHoaDon(String id) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        InThongTinHoaDonResponse inThongTinHoaDonResponse = hoaDonMapper.hoaDonToInThongTinHoaDonResponse(hoaDon);
        List<HoaDonChiTiet> chiTietList = hoaDonChiTietRepository.findByHoaDon(hoaDon);
        List<ThongTinSanPhamInHoaDonResponse> listSp = new ArrayList<>();
        for (int i = 0; i < chiTietList.size(); i++) {
            ThongTinSanPhamInHoaDonResponse sp = hoaDonMapper.hoaDonChiTietToThongTinSanPhamInHoaDonResponse(chiTietList.get(i));
            sp.setStt((long) (i + 1));
            listSp.add(sp);
        }
        inThongTinHoaDonResponse.setListSp(listSp);

        if (hoaDon.getLoaiHoaDon() == EntityLoaiHoaDon.TAI_QUAY) {
            inThongTinHoaDonResponse.setHoVaTenKhachHang(null);
            inThongTinHoaDonResponse.setSoDienThoaiKhachHang(null);
            inThongTinHoaDonResponse.setDiaChiKhachHang(null);
        }
        byte[] pdfBytes = pdfExportService.xuatPdfHoaDon(inThongTinHoaDonResponse);

        String base64Pdf = Base64.getEncoder().encodeToString(pdfBytes);
        return new ResponseObject<>(base64Pdf, HttpStatus.OK, "Xuất hóa đơn thành công");


    }

    @Override
    public ResponseObject<?> chuyenTTTuChoXacNhanSangDaXacNhan(String id, ChuyenTrangThaiHoaDonRequest request) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
        }
        HoaDon hoaDon = hoaDonOptional.get();
        if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_XAC_NHAN)) {
            String mes = "Chuyển trạng thái";
            hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_XAC_NHAN);
            LichSuHoaDon lichSuHoaDon = new LichSuHoaDon();
            lichSuHoaDon.setHoaDon(hoaDon);
    lichSuHoaDon.setGhiChu(Helper.normalizeSpace(request.getGhiChu()));
            lichSuHoaDon.setHanhDong(mes);
            lichSuHoaDonRepository.save(lichSuHoaDon);
            return new ResponseObject<>(null, HttpStatus.OK, mes);
        } else {
            return new ResponseObject<>(null, HttpStatus.OK, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
        }
    }

    @Override
    public ResponseObject<?> chuyenTTTuDaXacNhanSangChoGiaoHang(String id, ChuyenTrangThaiHoaDonRequest request) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
        }
        HoaDon hoaDon = hoaDonOptional.get();
        if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DA_XAC_NHAN)) {
            String mes = "Chuyển trạng thái";
            hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.CHO_GIAO_HANG);
            LichSuHoaDon lichSuHoaDon = new LichSuHoaDon();
            lichSuHoaDon.setHoaDon(hoaDon);
            lichSuHoaDon.setGhiChu(Helper.normalizeSpace(request.getGhiChu()));
            lichSuHoaDon.setHanhDong(mes);
            lichSuHoaDonRepository.save(lichSuHoaDon);
            return new ResponseObject<>(null, HttpStatus.OK, mes);
        } else {
            return new ResponseObject<>(null, HttpStatus.OK, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
        }
    }

    @Override
    public ResponseObject<?> chuyenTTTuChoGiaoHangSangDangGiaoHang(String id, ChuyenTrangThaiHoaDonRequest request) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_GIAO_HANG)) {
            String mes = "Chuyển trạng thái";
            hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DANG_GIAO_HANG);
            LichSuHoaDon lichSuHoaDon = new LichSuHoaDon();
            lichSuHoaDon.setHoaDon(hoaDon);
            lichSuHoaDon.setGhiChu(Helper.normalizeSpace(request.getGhiChu()));
            lichSuHoaDon.setHanhDong(mes);
            lichSuHoaDonRepository.save(lichSuHoaDon);
            return new ResponseObject<>(null, HttpStatus.OK, mes);
        } else {
            return new ResponseObject<>(null, HttpStatus.OK, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
        }
    }

    @Override
    public ResponseObject<?> chuyenTTTuDangGiaoHangSangDaGiaoHang(String id, ChuyenTrangThaiHoaDonRequest request) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DANG_GIAO_HANG)) {
            String mes = "Chuyển trạng thái";
            hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_GIAO_HANG);
            LichSuHoaDon lichSuHoaDon = new LichSuHoaDon();
            lichSuHoaDon.setHoaDon(hoaDon);
            lichSuHoaDon.setGhiChu(Helper.normalizeSpace(request.getGhiChu()));
            lichSuHoaDon.setHanhDong(mes);
            lichSuHoaDonRepository.save(lichSuHoaDon);
            return new ResponseObject<>(null, HttpStatus.OK, mes);
        } else {
            return new ResponseObject<>(null, HttpStatus.OK, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
        }
    }


    @Override
    public ResponseObject<?> chuyenTTTuDaGiaoHangSangDaHoanThanh(String id, ChuyenTrangThaiHoaDonRequest request) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DA_GIAO_HANG)) {
            String mes = "Chuyển trạng thái";
            hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HOAN_THANH);
            LichSuHoaDon lichSuHoaDon = new LichSuHoaDon();
            lichSuHoaDon.setHoaDon(hoaDon);
            lichSuHoaDon.setGhiChu(Helper.normalizeSpace(request.getGhiChu()));
            lichSuHoaDon.setHanhDong(mes);
            lichSuHoaDonRepository.save(lichSuHoaDon);
            return new ResponseObject<>(null, HttpStatus.OK, mes);
        } else {
            return new ResponseObject<>(null, HttpStatus.OK, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
        }
    }

    @Override
    public ResponseObject<?> chuyenTTChoXacNhanSangHuy(String id, ChuyenTrangThaiHoaDonRequest request) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_XAC_NHAN) || hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_GIAO_HANG)) {
            String mes = "Chuyển trạng thái";
            hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HUY);
            LichSuHoaDon lichSuHoaDon = new LichSuHoaDon();
            lichSuHoaDon.setHoaDon(hoaDon);
            lichSuHoaDon.setGhiChu(Helper.normalizeSpace(request.getGhiChu()));
            lichSuHoaDon.setHanhDong(mes);
            lichSuHoaDonRepository.save(lichSuHoaDon);
            return new ResponseObject<>(null, HttpStatus.OK, mes);
        } else {
            return new ResponseObject<>(null, HttpStatus.OK, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
        }
    }

    @Override
    @Transactional
    public ResponseObject<?> hoanTien(String id) {
        Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
        if (!hoaDonOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");

        }
        HoaDon hoaDon = hoaDonOptional.get();
        if (!hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DA_HUY)) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái để hoàn tiền ");
        }
        List<HoaDonChiTiet> list = hoaDonChiTietRepository.findByHoaDon(hoaDon);
        Map<String, Long> hoanSLSP = new HashMap<String, Long>();
        for (HoaDonChiTiet hdct : list) {
            hoanSLSP.put(hdct.getSanPhamChiTiet().getId(), hdct.getSoLuong());
        }
        for (Map.Entry<String, Long> entry : hoanSLSP.entrySet()) {
            Optional<SanPhamChiTiet> sanPhamChiTietOptional = sanPhamChiTietRepository.findById(entry.getKey());
            if (!sanPhamChiTietOptional.isPresent()) {
                throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm chi tiết");
            }
            SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietOptional.get();
            sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() + entry.getValue());
            sanPhamChiTietRepository.save(sanPhamChiTiet);
        }
        Optional<List<HinhThucThanhToan>>optionalHinhThucThanhToans=hinhThucThanhToanRepository.findAllByHoaDon(hoaDon);
        if (optionalHinhThucThanhToans.isEmpty()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy httt");
        }
        List<HinhThucThanhToan> hinhThucThanhToans=optionalHinhThucThanhToans.get();
        if (hinhThucThanhToans.isEmpty()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Không có hình thức thanh toán nào");
        }

        HinhThucThanhToan hinhThucThanhToan=new HinhThucThanhToan();
        hinhThucThanhToan.setHoaDon(hoaDon);

        hinhThucThanhToan.setSoTien(hoaDon.getTongTienSauGiam());
        hinhThucThanhToan.setThoiGianThanhToan(LocalDateTime.now());
        hinhThucThanhToan.setPhuongThucThanhToan(hinhThucThanhToans.get(0).getPhuongThucThanhToan());
        hinhThucThanhToanRepository.save(hinhThucThanhToan);
        hoaDon.setDaHoanPhi(EntityDaHoanPhi.DA_HOAN_PHI);
        aDHoaDonRepository.save(hoaDon);
        return new ResponseObject<>(null, HttpStatus.OK, "Hoàn tiền thành công ");
    }

    @Override
    public ResponseObject<?> hienThiSoLuongDon(SearchHoaDonSoLuongRequest request) {
       return new ResponseObject<>(aDHoaDonRepository.getHienThiSoLuong(request),HttpStatus.OK,"Lấy số lượng trạng thái thành công");
    }

}
