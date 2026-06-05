package udpm.hn.server.infrastructure.pdf;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.hoadon.dto.response.InThongTinHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.ThongTinSanPhamInHoaDonResponse;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class PdfExportService {
    private static final String FONT_PATH = "fonts/arial.ttf";

    private static final DeviceRgb COLOR_DIVIDER = new DeviceRgb(200, 200, 200);
    private static final DeviceRgb COLOR_TEXT = new DeviceRgb(30, 30, 30);
    private static final DeviceRgb COLOR_LABEL = new DeviceRgb(30, 30, 30);
    private static final DeviceRgb COLOR_SECTION = new DeviceRgb(20, 20, 20);

    private byte[] loadFontBytes() throws Exception {
        ClassPathResource resource = new ClassPathResource(FONT_PATH);
        try (InputStream is = resource.getInputStream()) {
            return is.readAllBytes();
        }
    }


    public byte[] xuatPdfHoaDon(InThongTinHoaDonResponse data) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);

            float estimatedHeight = 300f; // Tăng base height để an toàn
            for (ThongTinSanPhamInHoaDonResponse sp : data.getListSp()) {
                // Ước lượng số dòng của tên sản phẩm (chiếm khoảng 50% độ rộng)
                int nameLines = (sp.getTenSanPham() != null) ? (sp.getTenSanPham().length() / 20) + 1 : 1;
                int variantLines = (sp.getTenMauSac() != null || sp.getTenKichCo() != null) ? 1 : 0;
                estimatedHeight += ((nameLines + variantLines) * 12f) + 15f; 
            }
            
            if (data.getLoaiHoaDon() != EntityLoaiHoaDon.TAI_QUAY && data.getHoVaTenKhachHang() != null) {
                estimatedHeight += 70f;
                if (data.getGhiChu() != null && !data.getGhiChu().isBlank()) {
                    estimatedHeight += 30f;
                }
            }
            if (data.getTongTienGiamGia() != null && data.getTongTienGiamGia().compareTo(BigDecimal.ZERO) > 0) {
                estimatedHeight += 20f;
            }
            if (data.getPhiVanChuyen() != null && data.getPhiVanChuyen().compareTo(BigDecimal.ZERO) > 0) {
                estimatedHeight += 20f;
            }

            PageSize pageSize = new PageSize(226.77f, estimatedHeight);
            Document doc = new Document(pdf, pageSize);
            doc.setMargins(12, 10, 12, 10);

            byte[] fontBytes = loadFontBytes();
            PdfFont font = PdfFontFactory.createFont(fontBytes, PdfEncodings.IDENTITY_H,
                    PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
            PdfFont fontBold = PdfFontFactory.createFont(fontBytes, PdfEncodings.IDENTITY_H,
                    PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);

            float pageWidth = pageSize.getWidth() - 20;

            // ── HEADER ──
            doc.add(new Paragraph("Elora Fashion")
                    .setFont(fontBold).setFontSize(14).setBold()
                    .setFontColor(COLOR_SECTION)
                    .setTextAlignment(TextAlignment.CENTER).setMarginBottom(2));

            doc.add(new Paragraph("13 Trịnh Văn Bô, Xuân Phương, Hà Nội, Việt Nam")
                    .setFont(font).setFontSize(7.5f)
                    .setFontColor(COLOR_LABEL)
                    .setTextAlignment(TextAlignment.CENTER).setMarginBottom(6));

            addDivider(doc, pageWidth);

            // ── THÔNG TIN HÓA ĐƠN – 2 hàng, mỗi hàng 2 cột ──
            String ngayXuat = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yy"));

            // Hàng 1: Mã HĐ | Loại
            addTwoColumnRow(doc, font, fontBold,
                    "Mã HĐ:", data.getMaHoaDon(),
                    "Loại:", loaiHoaDonLabel(data.getLoaiHoaDon()));

            // Hàng 2: Mã GG (nếu có) | Ngày xuất
            if (data.getMaPhieuGiamGia() != null && !data.getMaPhieuGiamGia().isBlank()) {
                addTwoColumnRow(doc, font, fontBold,
                        "Mã GG:", data.getMaPhieuGiamGia(),
                        "Ngày:", ngayXuat);
            } else {
                addLabelValue(doc, font, fontBold, pageWidth, "Ngày:", ngayXuat);
            }

            // ── THÔNG TIN KHÁCH HÀNG ──
            if (data.getLoaiHoaDon() != EntityLoaiHoaDon.TAI_QUAY
                    && data.getHoVaTenKhachHang() != null) {

                addDivider(doc, pageWidth);
                doc.add(new Paragraph("Thông tin khách hàng")
                        .setFont(fontBold).setFontSize(8.5f).setBold()
                        .setFontColor(COLOR_SECTION)
                        .setMarginBottom(3));

                addLabelValue(doc, font, fontBold, pageWidth, "Họ tên:", data.getHoVaTenKhachHang());
                addLabelValue(doc, font, fontBold, pageWidth, "SĐT:", data.getSoDienThoaiKhachHang());
                addLabelValue(doc, font, fontBold, pageWidth, "Địa chỉ:", formatAddress(data.getDiaChiKhachHang()));
                if (data.getGhiChu() != null && !data.getGhiChu().isBlank()) {
                    addLabelValue(doc, font, fontBold, pageWidth, "Ghi chú:", data.getGhiChu());
                }
            }

            addDivider(doc, pageWidth);



            // Header cột
            Table spHeader = new Table(UnitValue.createPercentArray(new float[]{50, 15, 35}))
                    .setWidth(UnitValue.createPercentValue(100))
                    .setBorder(Border.NO_BORDER)
                    .setMarginBottom(2);

            spHeader.addCell(new Cell()
                    .add(new Paragraph("Tên sản phẩm")
                            .setFont(font).setFontSize(10f)
                            .setFontColor(COLOR_LABEL))
                    .setBorder(Border.NO_BORDER));
            spHeader.addCell(new Cell()
                    .add(new Paragraph("SL")
                            .setFont(font).setFontSize(10f)
                            .setFontColor(COLOR_LABEL)
                            .setTextAlignment(TextAlignment.CENTER))
                    .setBorder(Border.NO_BORDER));
            spHeader.addCell(new Cell()
                    .add(new Paragraph("Thành tiền")
                            .setFont(font).setFontSize(10f)
                            .setFontColor(COLOR_LABEL)
                            .setTextAlignment(TextAlignment.RIGHT))
                    .setBorder(Border.NO_BORDER));
            doc.add(spHeader);

            int stt = 1;
            for (ThongTinSanPhamInHoaDonResponse sp : data.getListSp()) {
                String tenSp = stt + ". " + sp.getTenSanPham();
                if (sp.getTenMauSac() != null) tenSp += "\n    " + sp.getTenMauSac();
                if (sp.getTenKichCo() != null) tenSp += " | " + sp.getTenKichCo();

                Table rowTable = new Table(UnitValue.createPercentArray(new float[]{50, 15, 35}))
                        .setWidth(UnitValue.createPercentValue(100))
                        .setBorder(Border.NO_BORDER)
                        .setMarginBottom(3);

                rowTable.addCell(new Cell()
                        .add(new Paragraph(tenSp)
                                .setFont(font).setFontSize(8f)
                                .setFontColor(COLOR_TEXT))
                        .setBorder(Border.NO_BORDER));

                rowTable.addCell(new Cell()
                        .add(new Paragraph(String.valueOf(sp.getSoLuong()))
                                .setFont(font).setFontSize(8f)
                                .setFontColor(COLOR_TEXT)
                                .setTextAlignment(TextAlignment.CENTER))
                        .setBorder(Border.NO_BORDER));

                rowTable.addCell(new Cell()
                        .add(new Paragraph(formatMoney(sp.getThanhTien()))
                                .setFont(fontBold).setFontSize(8f)
                                .setFontColor(COLOR_TEXT)
                                .setTextAlignment(TextAlignment.RIGHT))
                        .setBorder(Border.NO_BORDER));

                doc.add(rowTable);
                stt++;
            }

            addDivider(doc, pageWidth);

            // ── TỔNG TIỀN ──
            addMoneyRow(doc, font, fontBold, pageWidth,
                    "Tổng tiền hàng:", formatMoney(data.getTongTienTruocGiam()), false);

            if (data.getTongTienGiamGia() != null
                    && data.getTongTienGiamGia().compareTo(BigDecimal.ZERO) > 0) {
                addMoneyRow(doc, font, fontBold, pageWidth,
                        "Giảm giá:", "-" + formatMoney(data.getTongTienGiamGia()), false);
            }

            if (data.getPhiVanChuyen() != null
                    && data.getPhiVanChuyen().compareTo(BigDecimal.ZERO) > 0) {
                addMoneyRow(doc, font, fontBold, pageWidth,
                        "Phí vận chuyển:", formatMoney(data.getPhiVanChuyen()), false);
            }

            addMoneyRow(doc, font, fontBold, pageWidth,
                    "Tổng cộng:", formatMoney(data.getTongTienSauGiam()), true);

            addDivider(doc, pageWidth);

            // ── FOOTER: QR bên trái, cảm ơn bên phải ──
            byte[] qrBytes = taoQrCode(data.getId(), 90);

            Table footer = new Table(UnitValue.createPercentArray(new float[]{35, 65}))
                    .setWidth(UnitValue.createPercentValue(100))
                    .setBorder(Border.NO_BORDER)
                    .setMarginTop(4);

            Image qrImage = new Image(ImageDataFactory.create(qrBytes))
                    .setWidth(60).setHeight(60);
            footer.addCell(new Cell()
                    .add(qrImage)
                    .setBorder(Border.NO_BORDER)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE));

            footer.addCell(new Cell()
                    .add(new Paragraph("****** CẢM ƠN\nQUÝ KHÁCH ******")
                            .setFont(fontBold).setFontSize(8f)
                            .setFontColor(COLOR_SECTION)
                            .setTextAlignment(TextAlignment.CENTER))
                    .setBorder(Border.NO_BORDER)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE));

            doc.add(footer);

            doc.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Lỗi xuất PDF hóa đơn: " + e.getMessage(), e);
        }
    }

    // ─────────────────────────────────────────────
    // HELPER: 2 cặp label:value trên cùng 1 hàng
    // ─────────────────────────────────────────────
    private void addTwoColumnRow(Document doc, PdfFont font, PdfFont bold,
                                 String label1, String value1,
                                 String label2, String value2) {
        Table row = new Table(UnitValue.createPercentArray(new float[]{50, 50}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBorder(Border.NO_BORDER)
                .setMarginBottom(3);

        Paragraph left = new Paragraph()
                .add(new Text(label1 + " ").setFont(font).setFontSize(8f)
                        .setFontColor(COLOR_LABEL))
                .add(new Text(value1 != null ? value1 : "").setFont(font).setFontSize(8f)
                        .setFontColor(COLOR_TEXT));
        row.addCell(new Cell().add(left).setBorder(Border.NO_BORDER));

        Paragraph right = new Paragraph()
                .add(new Text(label2 + " ").setFont(font).setFontSize(8f)
                        .setFontColor(COLOR_LABEL))
                .add(new Text(value2 != null ? value2 : "").setFont(font).setFontSize(8f)
                        .setFontColor(COLOR_TEXT));
        row.addCell(new Cell().add(right).setBorder(Border.NO_BORDER));

        doc.add(row);
    }

    // ─────────────────────────────────────────────
    // HELPER: đường kẻ ngang nét đứt
    // ─────────────────────────────────────────────
    private void addDivider(Document doc, float width) {
        Table divider = new Table(1)
                .setWidth(UnitValue.createPercentValue(100))
                .setBorderTop(new com.itextpdf.layout.borders.DashedBorder(COLOR_DIVIDER, 0.5f))
                .setBorderBottom(Border.NO_BORDER)
                .setBorderLeft(Border.NO_BORDER)
                .setBorderRight(Border.NO_BORDER)
                .setMarginTop(4).setMarginBottom(4);
        doc.add(divider);
    }

    // ─────────────────────────────────────────────
    // HELPER: hàng label: value (dùng cho KH, ghi chú...)
    // ─────────────────────────────────────────────
    private void addLabelValue(Document doc, PdfFont font, PdfFont bold,
                               float pageWidth, String label, String value) {
        Paragraph p = new Paragraph()
                .add(new Text(label + " ").setFont(font).setFontSize(8f)
                        .setFontColor(COLOR_LABEL))
                .add(new Text(value != null ? value : "").setFont(font).setFontSize(8f)
                        .setFontColor(COLOR_TEXT))
                .setMarginBottom(2);
        doc.add(p);
    }

    // ─────────────────────────────────────────────
    // HELPER: hàng tiền
    // ─────────────────────────────────────────────
    private void addMoneyRow(Document doc, PdfFont font, PdfFont bold,
                             float pageWidth, String label, String value,
                             boolean isTotal) {
        Table row = new Table(UnitValue.createPercentArray(new float[]{60, 40}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBorder(Border.NO_BORDER)
                .setMarginBottom(isTotal ? 3 : 1);

        float fs = isTotal ? 10.5f : 8.5f;

        row.addCell(new Cell()
                .add(new Paragraph(label)
                        .setFont(isTotal ? bold : font)
                        .setFontSize(fs)
                        .setFontColor(isTotal ? COLOR_SECTION : COLOR_LABEL))
                .setBorder(Border.NO_BORDER));

        row.addCell(new Cell()
                .add(new Paragraph(value)
                        .setFont(isTotal ? bold : font)
                        .setFontSize(fs)
                        .setBold()
                        .setFontColor(isTotal ? COLOR_SECTION : COLOR_TEXT)
                        .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER));

        doc.add(row);
    }

    // ─────────────────────────────────────────────
    // HELPER: tạo QR code
    // ─────────────────────────────────────────────
    private byte[] taoQrCode(String text, int size) throws Exception {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.MARGIN, 1);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        BitMatrix matrix = new MultiFormatWriter()
                .encode(text, BarcodeFormat.QR_CODE, size, size, hints);

        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                image.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", out);
        return out.toByteArray();
    }

    // ─────────────────────────────────────────────
    // HELPER: format tiền VND
    // ─────────────────────────────────────────────
    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "0 đ";
        return NumberFormat.getNumberInstance(new Locale("vi", "VN"))
                .format(amount) + " đ";
    }

    // ─────────────────────────────────────────────
    // HELPER: label loại hóa đơn
    // ─────────────────────────────────────────────
    private String loaiHoaDonLabel(EntityLoaiHoaDon loai) {
        if (loai == null) return "";
        return switch (loai) {
            case TAI_QUAY -> "Tại Quầy";
            case GIAO_HANG -> "Giao Hàng";
            case TRUC_TUYEN -> "Trực Tuyến";
        };
    }

    // ─────────────────────────────────────────────
    // HELPER: format địa chỉ JSON
    // ─────────────────────────────────────────────
    private String formatAddress(String addressStr) {
        if (addressStr == null) return "";
        String trimmed = addressStr.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode node = mapper.readTree(trimmed);
                String chiTiet = node.has("diaChiChiTiet") && !node.get("diaChiChiTiet").isNull() ? node.get("diaChiChiTiet").asText() : "";
                String phuongXa = node.has("phuongXa") && !node.get("phuongXa").isNull() ? node.get("phuongXa").asText() : "";
                String tinhThanh = node.has("tinhThanh") && !node.get("tinhThanh").isNull() ? node.get("tinhThanh").asText() : "";
                return String.format("%s, %s, %s", chiTiet, phuongXa, tinhThanh).replaceAll("^, |, $|(?<=, )(?=,)", "").trim();
            } catch (Exception e) {
                // Return original string if parse fails
            }
        }
        return addressStr;
    }
}