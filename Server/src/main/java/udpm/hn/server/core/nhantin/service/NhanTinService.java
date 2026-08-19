package udpm.hn.server.core.nhantin.service;

import java.util.List;
import java.util.Map;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.nhantin.request.DanhGiaPhienChatRequest;
import udpm.hn.server.core.nhantin.request.MarkAsReadRequest;
import udpm.hn.server.core.nhantin.request.NhanPhienChatRequest;
import udpm.hn.server.core.nhantin.request.SendMessageRequest;
import udpm.hn.server.core.nhantin.request.TaoPhienChatRequest;
import udpm.hn.server.core.nhantin.response.PhienChatResponse;
import udpm.hn.server.core.nhantin.response.TinNhanResponse;

public interface NhanTinService {
  ResponseObject<TinNhanResponse> sendMessage(SendMessageRequest request);

  ResponseObject<List<TinNhanResponse>> getMessagesByPhienChatID(String phienChatID);

  ResponseObject<Void> nhanPhienChat(NhanPhienChatRequest request);

  ResponseObject<List<PhienChatResponse>> getPhienChatForNhanVien(String nhanVienId);

  ResponseObject<List<PhienChatResponse>> getClosedPhienChatForNhanVien(String nhanVienId);

  ResponseObject<Void> markAsRead(MarkAsReadRequest request);

  ResponseObject<PhienChatResponse> taoPhienChat(TaoPhienChatRequest request);

  ResponseObject<PhienChatResponse> getPhienChatByKhachHangId(String khachHangId);

  ResponseObject<List<PhienChatResponse>> getClosedPhienChatByKhachHangId(String khachHangId);

  ResponseObject<List<PhienChatResponse>> getDanhSachPhienChatChuaNhan();

  ResponseObject<List<PhienChatResponse>> getDanhSachPhienChatChuaNhanTuNhanVien();

  ResponseObject<PhienChatResponse> getPhienChatById(String phienChatId);

  ResponseObject<Void> chuyenSangNhanVien(String phienChatId);

  ResponseObject<Void> ketThucPhienChat(String phienChatId);

  ResponseObject<Void> danhGiaPhienChat(DanhGiaPhienChatRequest request);

  ResponseObject<Void> boQuaDanhGiaPhienChat(String phienChatId);

  // AI
  ResponseObject<PhienChatResponse> getPhienChatAiByKhachHangId(String khachHangId);

  ResponseObject<PhienChatResponse> getPhienChatAiByNhanVienId(String nhanVienId);

  ResponseObject<PhienChatResponse> taoPhienChatAi(TaoPhienChatRequest request);

  ResponseObject<List<TinNhanResponse>> getMessagesByPhienChatAiID(String phienChatAiId);

  ResponseObject<TinNhanResponse> sendAiMessage(SendMessageRequest request);

  ResponseObject<Map<String, Object>> getAdminTodaySummaryData();
}
