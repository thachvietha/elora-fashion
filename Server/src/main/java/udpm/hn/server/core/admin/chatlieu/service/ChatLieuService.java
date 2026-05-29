package udpm.hn.server.core.admin.chatlieu.service;

import udpm.hn.server.core.admin.chatlieu.dto.request.AddChatLieuRequest;
import udpm.hn.server.core.admin.chatlieu.dto.request.SearchChatLieuRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface ChatLieuService {

  ResponseObject<?> getAllChatLieu(SearchChatLieuRequest request);

  ResponseObject<?> getDetailChatLieu(String id);

  ResponseObject<?> addChatLieu(AddChatLieuRequest request);

  ResponseObject<?> updateChatLieu(String id, AddChatLieuRequest request);

  ResponseObject<?> changeStatusChatLieu(String id);

  ResponseObject<byte[]> exportExcelChatLieu(SearchChatLieuRequest request);
}
