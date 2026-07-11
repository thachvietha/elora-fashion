package udpm.hn.server.core.admin.chatlieu.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.chatlieu.dto.request.AddChatLieuRequest;
import udpm.hn.server.core.admin.chatlieu.dto.request.SearchChatLieuRequest;
import udpm.hn.server.core.admin.chatlieu.service.ChatLieuService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_CHAT_LIEU)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatLieuController {

  ChatLieuService chatLieuService;

  @GetMapping
  public ResponseEntity<?> getAllChatLieu(SearchChatLieuRequest request) {
    return Helper.createResponseEntity(chatLieuService.getAllChatLieu(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailChatLieu(@PathVariable String id) {
    return Helper.createResponseEntity(chatLieuService.getDetailChatLieu(id));
  }

  @PostMapping
  public ResponseEntity<?> addChatLieu(@RequestBody AddChatLieuRequest request) {
    return Helper.createResponseEntity(chatLieuService.addChatLieu(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateChatLieu(
      @PathVariable String id, @RequestBody AddChatLieuRequest request) {
    return Helper.createResponseEntity(chatLieuService.updateChatLieu(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusChatLieu(@PathVariable String id) {
    return Helper.createResponseEntity(chatLieuService.changeStatusChatLieu(id));
  }

  @PostMapping("/export-excel")
  public ResponseEntity<byte[]> exportExcel(SearchChatLieuRequest request) {
    var response = chatLieuService.exportExcelChatLieu(request);
    if (!response.isSuccess()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_chat_lieu.xlsx")
        .contentType(
            MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(response.getData());
  }
}
