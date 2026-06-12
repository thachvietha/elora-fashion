package udpm.hn.server.core.admin.hoatiet.service;

import udpm.hn.server.core.admin.hoatiet.dto.request.AddHoaTietRequest;
import udpm.hn.server.core.admin.hoatiet.dto.request.SearchHoaTietRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface HoaTietService {

  ResponseObject<?> getAllHoaTiet(SearchHoaTietRequest request);

  ResponseObject<?> getDetailHoaTiet(String id);

  ResponseObject<?> addHoaTiet(AddHoaTietRequest request);

  ResponseObject<?> updateHoaTiet(String id, AddHoaTietRequest request);

  ResponseObject<?> changeStatusHoaTiet(String id);

  ResponseObject<byte[]> exportExcelHoaTiet(SearchHoaTietRequest request);
}
