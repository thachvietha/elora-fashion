package udpm.hn.server.core.admin.chatlieu.service.impl;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.chatlieu.dto.request.AddChatLieuRequest;
import udpm.hn.server.core.admin.chatlieu.dto.request.SearchChatLieuRequest;
import udpm.hn.server.core.admin.chatlieu.dto.response.ChatLieuResponse;
import udpm.hn.server.core.admin.chatlieu.repository.ADChatLieuRepository;
import udpm.hn.server.core.admin.chatlieu.service.ChatLieuService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.ChatLieu;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatLieuServiceImpl implements ChatLieuService {

  ADChatLieuRepository chatLieuRepository;

  @Override
  public ResponseObject<?> getAllChatLieu(SearchChatLieuRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(chatLieuRepository.getAllChatLieu(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách chất liệu thành công");
  }

  @Override
  public ResponseObject<?> getDetailChatLieu(String id) {
    return chatLieuRepository
        .getDetailById(id)
        .map(data -> new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết chất liệu thành công"))
        .orElseGet(
            () -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Chất liệu không tồn tại"));
  }

  @Override
  public ResponseObject<?> addChatLieu(AddChatLieuRequest request) {
    String tenChatLieu = ProductValidationUtils.normalizeName(request.getTenChatLieu());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenChatLieu, "Tên chất liệu", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    if (chatLieuRepository.existsByTenChatLieuIgnoreCase(tenChatLieu)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên chất liệu đã tồn tại");
    }
    ChatLieu chatLieu = new ChatLieu();
    chatLieu.setMaChatLieu(generateMaChatLieu());
    chatLieu.setTenChatLieu(tenChatLieu);
    chatLieuRepository.save(chatLieu);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo chất liệu thành công");
  }

  @Override
  public ResponseObject<?> updateChatLieu(String id, AddChatLieuRequest request) {
    Optional<ChatLieu> chatLieuOptional = chatLieuRepository.findById(id);
    if (chatLieuOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Chất liệu không tồn tại");
    }
    String tenChatLieu = ProductValidationUtils.normalizeName(request.getTenChatLieu());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenChatLieu, "Tên chất liệu", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    ChatLieu chatLieu = chatLieuOptional.get();
    if (chatLieuRepository.existsByTenChatLieuIgnoreCaseAndIdNot(tenChatLieu, chatLieu.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên chất liệu đã tồn tại");
    }
    chatLieu.setTenChatLieu(tenChatLieu);
    chatLieuRepository.save(chatLieu);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật chất liệu thành công");
  }

  @Override
  public ResponseObject<?> changeStatusChatLieu(String id) {
    Optional<ChatLieu> chatLieuOptional = chatLieuRepository.findById(id);
    if (chatLieuOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Chất liệu không tồn tại");
    }
    ChatLieu chatLieu = chatLieuOptional.get();
    chatLieu.setTrangThai(
        EntityStatus.ACTIVE.equals(chatLieu.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE);
    chatLieuRepository.save(chatLieu);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái chất liệu thành công");
  }

  @Override
  public ResponseObject<byte[]> exportExcelChatLieu(SearchChatLieuRequest request) {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("Chat lieu");
      Row header = sheet.createRow(0);
      String[] headers = {
        "STT", "Mã chất liệu", "Tên chất liệu", "Trạng thái", "Ngày tạo", "Người tạo"
      };
      for (int i = 0; i < headers.length; i++) {
        header.createCell(i).setCellValue(headers[i]);
      }
      List<ChatLieuResponse> data = chatLieuRepository.getAllChatLieuForExport(request);
      for (int i = 0; i < data.size(); i++) {
        ChatLieuResponse item = data.get(i);
        Row row = sheet.createRow(i + 1);
        row.createCell(0).setCellValue(i + 1);
        row.createCell(1).setCellValue(item.getMaChatLieu());
        row.createCell(2).setCellValue(item.getTenChatLieu());
        row.createCell(3)
            .setCellValue(
                EntityStatus.ACTIVE.ordinal() == item.getTrangThai()
                    ? "Hoạt động"
                    : "Ngừng hoạt động");
        row.createCell(4)
            .setCellValue(
                item.getNgayTao() == null
                    ? ""
                    : Helper.formatDate(
                        java.time.Instant.ofEpochMilli(item.getNgayTao())
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate(),
                        "dd/MM/yyyy"));
        row.createCell(5).setCellValue(item.getNguoiTao() == null ? "" : item.getNguoiTao());
      }
      for (int i = 0; i < headers.length; i++) {
        sheet.autoSizeColumn(i);
      }
      workbook.write(out);
      return ResponseObject.successForward(out.toByteArray(), "Xuất Excel thành công");
    } catch (Exception e) {
      return ResponseObject.errorForward("Xuất Excel thất bại", HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  private String generateMaChatLieu() {
    int sequence = Optional.ofNullable(chatLieuRepository.getNextMaChatLieuSequence()).orElse(1);
    String maChatLieu = "CL" + sequence;
    while (chatLieuRepository.existsByMaChatLieu(maChatLieu)) {
      sequence++;
      maChatLieu = "CL" + sequence;
    }
    return maChatLieu;
  }
}
