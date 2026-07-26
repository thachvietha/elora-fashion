package udpm.hn.server.core.admin.thongbao.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.thongbao.service.ThongBaoService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_PREFIX + "/thong-bao")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ThongBaoController {

  ThongBaoService thongBaoService;

  @GetMapping
  public ResponseEntity<?> getAllThongBao() {
    return Helper.createResponseEntity(thongBaoService.getAllThongBao());
  }

  @GetMapping("/count-chua-xem")
  public ResponseEntity<?> getCountChuaXem() {
    return Helper.createResponseEntity(thongBaoService.getCountChuaXem());
  }

  @PatchMapping("/{id}/da-xem")
  public ResponseEntity<?> markAsRead(@PathVariable String id) {
    return Helper.createResponseEntity(thongBaoService.markAsRead(id));
  }

  @PatchMapping("/da-xem-tat-ca")
  public ResponseEntity<?> markAllAsRead() {
    return Helper.createResponseEntity(thongBaoService.markAllAsRead());
  }
}
