package udpm.hn.server.core.admin.thongbao.service.impl;

import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.thongbao.dto.ThongBaoResponse;
import udpm.hn.server.core.admin.thongbao.repository.ThongBaoRepository;
import udpm.hn.server.core.admin.thongbao.service.ThongBaoService;
import udpm.hn.server.core.common.base.ResponseObject;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ThongBaoServiceImpl implements ThongBaoService {

  ThongBaoRepository thongBaoRepository;

  @Override
  public ResponseObject<?> getAllThongBao() {
    List<ThongBaoResponse> list = thongBaoRepository.findAllThongBao();
    return new ResponseObject<>(list, HttpStatus.OK, "Lấy danh sách thông báo thành công!");
  }

  @Override
  public ResponseObject<?> getCountChuaXem() {
    long count = thongBaoRepository.countChuaXem();
    return new ResponseObject<>(
        count, HttpStatus.OK, "Lấy số lượng thông báo chưa xem thành công!");
  }

  @Override
  public ResponseObject<?> markAsRead(String id) {
    thongBaoRepository.markAsRead(id);
    return new ResponseObject<>(null, HttpStatus.OK, "Đã đánh dấu đã xem!");
  }

  @Override
  public ResponseObject<?> markAllAsRead() {
    thongBaoRepository.markAllAsRead();
    return new ResponseObject<>(null, HttpStatus.OK, "Đã đánh dấu tất cả đã xem!");
  }
}
