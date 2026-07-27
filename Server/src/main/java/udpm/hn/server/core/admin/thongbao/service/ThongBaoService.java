package udpm.hn.server.core.admin.thongbao.service;

import udpm.hn.server.core.common.base.ResponseObject;

public interface ThongBaoService {
  ResponseObject<?> getAllThongBao();

  ResponseObject<?> getCountChuaXem();

  ResponseObject<?> markAsRead(String id);

  ResponseObject<?> markAllAsRead();
}
