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

@Service
public class PdfExportService {
    private static final String FONT_PATH = "fonts/arial.ttf";

    // Màu xám nhẹ cho đường kẻ
    private static final DeviceRgb COLOR_DIVIDER   = new DeviceRgb(200, 200, 200);
    // Màu chữ chính — xám đậm vừa, không đen 100%
    private static final DeviceRgb COLOR_TEXT       = new DeviceRgb(50,  50,  50);
    // Màu chữ phụ (label)
    private static final DeviceRgb COLOR_LABEL      = new DeviceRgb(90,  90,  90);
    // Màu tiêu đề section
    private static final DeviceRgb COLOR_SECTION    = new DeviceRgb(30,  30,  30);

    private byte[] loadFontBytes() throws Exception {
        ClassPathResource resource = new ClassPathResource(FONT_PATH);
        try (InputStream is = resource.getInputStream()) {
            return is.readAllBytes();
        }
    }

    public byte[] xuatPdfHoaDon(InThongTinHoaDonResponse data) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter   writer = new PdfWriter(baos);
            PdfDocument pdf    = new PdfDocument(writer);

            // Khổ 80mm
            PageSize pageSize = new PageSize(226.77f, 900f);
            Document doc = new Document(pdf, pageSize);
            doc.setMargins(12, 10, 12, 10);

            byte[] fontBytes = loadFontBytes();
            PdfFont font     = PdfFontFactory.createFont(fontBytes, PdfEncodings.IDENTITY_H,
                    PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
            PdfFont fontBold = PdfFontFactory.createFont(fontBytes, PdfEncodings.IDENTITY_H,
                    PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);

            float pageWidth = pageSize.getWidth() - 20; // trừ margin 2 bên

            // ── HEADER ──
            doc.add(new Paragraph("Elora Fashion")
                    .setFont(fontBold).setFontSize(13).setBold()
                    .setFontColor(COLOR_SECTION)
                    .setTextAlignment(TextAlignment.CENTER).setMarginBottom(2));

            doc.add(new Paragraph("13 Trịnh Văn Bô, Xuân Phương, Hà Nội, Việt Nam")
                    .setFont(font).setFontSize(7.5f)
                    .setFontColor(COLOR_LABEL)
                    .setTextAlignment(TextAlignment.CENTER).setMarginBottom(6));

            addDivider(doc, pageWidth);

            // ── THÔNG TIN HÓA ĐƠN ──
            String ngayXuat = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

            addLabelValue(doc, font, fontBold, pageWidth, "Mã hóa đơn:",   data.getMaHoaDon());
            addLabelValue(doc, font, fontBold, pageWidth, "Loại hóa đơn:", loaiHoaDonLabel(data.getLoaiHoaDon()));
            addLabelValue(doc, font, fontBold, pageWidth, "Ngày xuất:",     ngayXuat);

            // ── THÔNG TIN KHÁCH HÀNG ──
            if (data.getLoaiHoaDon() != EntityLoaiHoaDon.TAI_QUAY
                    && data.getHoVaTenKhachHang() != null) {

                addDivider(doc, pageWidth);
                doc.add(new Paragraph("THÔNG TIN KHÁCH HÀNG")
                        .setFont(fontBold).setFontSize(8).setBold()
                        .setFontColor(COLOR_SECTION)
                        .setMarginBottom(3));

                addLabelValue(doc, font, fontBold, pageWidth, "Họ tên:",  data.getHoVaTenKhachHang());
                addLabelValue(doc, font, fontBold, pageWidth, "SĐT:",     data.getSoDienThoaiKhachHang());
                addLabelValue(doc, font, fontBold, pageWidth, "Địa chỉ:", data.getDiaChiKhachHang());
                if (data.getGhiChu() != null && !data.getGhiChu().isBlank()) {
                    addLabelValue(doc, font, fontBold, pageWidth, "Ghi chú:", data.getGhiChu());
                }
            }

            addDivider(doc, pageWidth);

            // ── DANH SÁCH SẢN PHẨM (không dùng bảng) ──
            doc.add(new Paragraph("SẢN PHẨM")
                    .setFont(fontBold).setFontSize(8).setBold()
                    .setFontColor(COLOR_SECTION)
                    .setMarginBottom(3));

            int stt = 1;
            for (ThongTinSanPhamInHoaDonResponse sp : data.getListSp()) {
                // Dòng 1: STT. Tên sản phẩm
                String tenSp = stt + ". " + sp.getTenSanPham();
                if (sp.getTenMauSac() != null) tenSp += " - " + sp.getTenMauSac();
                if (sp.getTenKichCo()  != null) tenSp += " | " + sp.getTenKichCo();

                doc.add(new Paragraph(tenSp)
                        .setFont(fontBold).setFontSize(8).setBold()
                        .setFontColor(COLOR_TEXT)
                        .setMarginBottom(1));

                // Dòng 2: SL x Đơn giá  →  Thành tiền (label trái, giá phải)
                Table rowTable = new Table(UnitValue.createPercentArray(new float[]{60, 40}))
                        .setWidth(UnitValue.createPercentValue(100))
                        .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                        .setMarginBottom(4);

                String slDonGia = "  SL: " + sp.getSoLuong()
                        + " × " + formatMoney(sp.getDonGia());

                rowTable.addCell(new Cell()
                        .add(new Paragraph(slDonGia)
                                .setFont(font).setFontSize(7.5f)
                                .setFontColor(COLOR_LABEL))
                        .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER));

                rowTable.addCell(new Cell()
                        .add(new Paragraph(formatMoney(sp.getThanhTien()))
                                .setFont(fontBold).setFontSize(7.5f).setBold()
                                .setFontColor(COLOR_TEXT)
                                .setTextAlignment(TextAlignment.RIGHT))
                        .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER));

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

            // Tổng cộng — in đậm, size lớn hơn
            addMoneyRow(doc, font, fontBold, pageWidth,
                    "TỔNG CỘNG:", formatMoney(data.getTongTienSauGiam()), true);

            addDivider(doc, pageWidth);

            // ── FOOTER: QR bên trái, cảm ơn bên phải ──
            byte[] qrBytes = taoQrCode(data.getMaHoaDon(), 80);

            Table footer = new Table(UnitValue.createPercentArray(new float[]{35, 65}))
                    .setWidth(UnitValue.createPercentValue(100))
                    .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                    .setMarginTop(4);

            // Cột trái: QR
            Image qrImage = new Image(ImageDataFactory.create(qrBytes))
                    .setWidth(60).setHeight(60);
            Table table = footer.addCell(new Cell()
                    .add(qrImage)
                    .setBorder(Border.NO_BORDER)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE));

            // Cột phải: cảm ơn
            footer.addCell(new Cell()
                    .add(new Paragraph("****** CẢM ƠN\nQUÝ KHÁCH ******")
                            .setFont(fontBold).setFontSize(8.5f).setBold()
                            .setFontColor(COLOR_SECTION)
                            .setTextAlignment(TextAlignment.CENTER))
                    .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE));

            doc.add(footer);

            doc.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Lỗi xuất PDF hóa đơn: " + e.getMessage(), e);
        }
    }

    // ─────────────────────────────────────────────
    // HELPER: đường kẻ ngang nhẹ
    // ─────────────────────────────────────────────
    private void addDivider(Document doc, float width) {
        Table divider = new Table(1)
                .setWidth(UnitValue.createPercentValue(100))
                .setBorderTop(new com.itextpdf.layout.borders.SolidBorder(COLOR_DIVIDER, 0.5f))
                .setBorderBottom(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setBorderLeft(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setBorderRight(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setMarginTop(4).setMarginBottom(4);
        doc.add(divider);
    }

    // ─────────────────────────────────────────────
    // HELPER: hàng label: value (label trái, value tự wrap)
    // ─────────────────────────────────────────────
    private void addLabelValue(Document doc, PdfFont font, PdfFont bold,
                               float pageWidth, String label, String value) {
        Paragraph p = new Paragraph()
                .add(new Text(label + " ").setFont(bold).setFontSize(8)
                        .setBold().setFontColor(COLOR_LABEL))
                .add(new Text(value != null ? value : "").setFont(font).setFontSize(8)
                        .setFontColor(COLOR_TEXT))
                .setMarginBottom(2);
        doc.add(p);
    }

    // ─────────────────────────────────────────────
    // HELPER: hàng tiền — label bên trái, số tiền bên phải
    // ─────────────────────────────────────────────
    private void addMoneyRow(Document doc, PdfFont font, PdfFont bold,
                             float pageWidth, String label, String value,
                             boolean isTotal) {
        Table row = new Table(UnitValue.createPercentArray(new float[]{60, 40}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setMarginBottom(isTotal ? 3 : 1);

        float fs = isTotal ? 10f : 8f;

        Cell labelCell = new Cell()
                .add(new Paragraph(label)
                        .setFont(isTotal ? bold : font)
                        .setFontSize(fs)
                        .setFontColor(isTotal ? COLOR_SECTION : COLOR_LABEL)
                        .setBold())
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);

        Cell valueCell = new Cell()
                .add(new Paragraph(value)
                        .setFont(bold).setFontSize(fs).setBold()
                        .setFontColor(isTotal ? COLOR_SECTION : COLOR_TEXT)
                        .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);

        row.addCell(labelCell);
        row.addCell(valueCell);
        doc.add(row);
    }

    // ─────────────────────────────────────────────
    // HELPER: tạo QR code PNG bytes từ text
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
            case TAI_QUAY   -> "Tại Quầy";
            case GIAO_HANG  -> "Giao Hàng";
            case TRUC_TUYEN -> "Trực Tuyến";
        };
    }

}