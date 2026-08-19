package udpm.hn.server.core.nhantin.controller;

import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.nhantin.request.DanhGiaPhienChatRequest;
import udpm.hn.server.core.nhantin.request.MarkAsReadRequest;
import udpm.hn.server.core.nhantin.request.NhanPhienChatRequest;
import udpm.hn.server.core.nhantin.request.SendMessageRequest;
import udpm.hn.server.core.nhantin.request.TaoPhienChatRequest;
import udpm.hn.server.core.nhantin.service.NhanTinService;
import udpm.hn.server.infrastructure.cloudinary.service.CloudinaryServiceOk;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequestMapping(MappingConstants.API_COMMON + "/nhan-tin")
@RequiredArgsConstructor
public class NhanTinController {

  private final NhanTinService nhanTinService;
  private final CloudinaryServiceOk cloudinaryService;

  @PostMapping("/send")
  public ResponseEntity<?> sendMessage(@RequestBody SendMessageRequest request) {
    return Helper.createResponseEntity(nhanTinService.sendMessage(request));
  }

  @GetMapping("/phien-chat/{phienChatId}")
  public ResponseEntity<?> getMessagesByPhienChatID(@PathVariable String phienChatId) {
    return Helper.createResponseEntity(nhanTinService.getMessagesByPhienChatID(phienChatId));
  }

  @PostMapping("/nhan-phien-chat")
  public ResponseEntity<?> nhanPhienChat(@RequestBody NhanPhienChatRequest request) {
    return Helper.createResponseEntity(nhanTinService.nhanPhienChat(request));
  }

  @GetMapping("/phien-chat/nhan-vien/{nhanVienId}")
  public ResponseEntity<?> getPhienChatForNhanVien(@PathVariable String nhanVienId) {
    return Helper.createResponseEntity(nhanTinService.getPhienChatForNhanVien(nhanVienId));
  }

  @GetMapping("/phien-chat/nhan-vien/{nhanVienId}/closed")
  public ResponseEntity<?> getClosedPhienChatForNhanVien(@PathVariable String nhanVienId) {
    return Helper.createResponseEntity(nhanTinService.getClosedPhienChatForNhanVien(nhanVienId));
  }

  @PostMapping("/mark-as-read")
  public ResponseEntity<?> markAsRead(@RequestBody MarkAsReadRequest request) {
    return Helper.createResponseEntity(nhanTinService.markAsRead(request));
  }

  @PostMapping("/tao-phien-chat")
  public ResponseEntity<?> taoPhienChat(@RequestBody TaoPhienChatRequest request) {
    return Helper.createResponseEntity(nhanTinService.taoPhienChat(request));
  }

  @GetMapping("/phien-chat/khach-hang/{khachHangId}")
  public ResponseEntity<?> getPhienChatByKhachHangId(@PathVariable String khachHangId) {
    return Helper.createResponseEntity(nhanTinService.getPhienChatByKhachHangId(khachHangId));
  }

  @GetMapping("/phien-chat/khach-hang/{khachHangId}/closed")
  public ResponseEntity<?> getClosedPhienChatByKhachHangId(@PathVariable String khachHangId) {
    return Helper.createResponseEntity(nhanTinService.getClosedPhienChatByKhachHangId(khachHangId));
  }

  @GetMapping("/phien-chat/chua-nhan")
  public ResponseEntity<?> getDanhSachPhienChatChuaNhan() {
    return Helper.createResponseEntity(nhanTinService.getDanhSachPhienChatChuaNhan());
  }

  @GetMapping("/phien-chat/chua-nhan/nhan-vien")
  public ResponseEntity<?> getDanhSachPhienChatChuaNhanTuNhanVien() {
    return Helper.createResponseEntity(nhanTinService.getDanhSachPhienChatChuaNhanTuNhanVien());
  }

  @GetMapping("/phien-chat/detail/{phienChatId}")
  public ResponseEntity<?> getPhienChatById(@PathVariable String phienChatId) {
    return Helper.createResponseEntity(nhanTinService.getPhienChatById(phienChatId));
  }

  @PostMapping("/chuyen-nhan-vien/{phienChatId}")
  public ResponseEntity<?> chuyenSangNhanVien(@PathVariable String phienChatId) {
    return Helper.createResponseEntity(nhanTinService.chuyenSangNhanVien(phienChatId));
  }

  @PostMapping("/ket-thuc/{phienChatId}")
  public ResponseEntity<?> ketThucPhienChat(@PathVariable String phienChatId) {
    return Helper.createResponseEntity(nhanTinService.ketThucPhienChat(phienChatId));
  }

  @PostMapping("/danh-gia")
  public ResponseEntity<?> danhGiaPhienChat(@Valid @RequestBody DanhGiaPhienChatRequest request) {
    return Helper.createResponseEntity(nhanTinService.danhGiaPhienChat(request));
  }

  @PostMapping("/bo-qua-danh-gia/{phienChatId}")
  public ResponseEntity<?> boQuaDanhGiaPhienChat(@PathVariable String phienChatId) {
    return Helper.createResponseEntity(nhanTinService.boQuaDanhGiaPhienChat(phienChatId));
  }

  @GetMapping("/ai/phien-chat/khach-hang/{khachHangId}")
  public ResponseEntity<?> getPhienChatAiByKhachHangId(@PathVariable String khachHangId) {
    return Helper.createResponseEntity(nhanTinService.getPhienChatAiByKhachHangId(khachHangId));
  }

  @GetMapping("/ai/phien-chat/nhan-vien/{nhanVienId}")
  public ResponseEntity<?> getPhienChatAiByNhanVienId(@PathVariable String nhanVienId) {
    return Helper.createResponseEntity(nhanTinService.getPhienChatAiByNhanVienId(nhanVienId));
  }

  @PostMapping("/ai/tao-phien-chat")
  public ResponseEntity<?> taoPhienChatAi(@RequestBody TaoPhienChatRequest request) {
    return Helper.createResponseEntity(nhanTinService.taoPhienChatAi(request));
  }

  @GetMapping("/ai/phien-chat/{phienChatAiId}")
  public ResponseEntity<?> getMessagesByPhienChatAiID(@PathVariable String phienChatAiId) {
    return Helper.createResponseEntity(nhanTinService.getMessagesByPhienChatAiID(phienChatAiId));
  }

  @PostMapping("/ai/send")
  public ResponseEntity<?> sendAiMessage(@RequestBody SendMessageRequest request) {
    return Helper.createResponseEntity(nhanTinService.sendAiMessage(request));
  }

  @GetMapping("/ai/admin/today-summary-data")
  public ResponseEntity<?> getAdminTodaySummaryData() {
    return Helper.createResponseEntity(nhanTinService.getAdminTodaySummaryData());
  }

  @PostMapping("/upload-anh")
  public ResponseEntity<?> uploadAnh(@RequestParam("file") MultipartFile file) {
    try {
      String url = cloudinaryService.uploadImage(file);
      return ResponseEntity.ok(
          new ResponseObject<>(
              Map.of("url", url), org.springframework.http.HttpStatus.OK, "Upload anh thanh cong"));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(
              new ResponseObject<>(
                  null,
                  org.springframework.http.HttpStatus.BAD_REQUEST,
                  "Upload anh that bai: " + e.getMessage()));
    }
  }
}
