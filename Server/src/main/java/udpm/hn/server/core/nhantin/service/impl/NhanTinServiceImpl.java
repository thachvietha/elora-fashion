package udpm.hn.server.core.nhantin.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.nhantin.request.MarkAsReadRequest;
import udpm.hn.server.core.nhantin.request.NhanPhienChatRequest;
import udpm.hn.server.core.nhantin.request.SendMessageRequest;
import udpm.hn.server.core.nhantin.request.TaoPhienChatRequest;
import udpm.hn.server.core.nhantin.response.PhienChatResponse;
import udpm.hn.server.core.nhantin.response.TinNhanResponse;
import udpm.hn.server.core.nhantin.service.NhanTinService;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.PhanCongChat;
import udpm.hn.server.entity.PhienChat;
import udpm.hn.server.entity.TinNhan;
import udpm.hn.server.entity.PhienChatAi;
import udpm.hn.server.entity.TinNhanAi;
import udpm.hn.server.entity.TinNhanAnh;
import udpm.hn.server.infrastructure.constant.EntityLoaiFile;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiGui;
import udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiTinNhan;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.repository.PhanCongChatRepository;
import udpm.hn.server.repository.PhienChatAiRepository;
import udpm.hn.server.repository.PhienChatRepository;
import udpm.hn.server.repository.TinNhanAiRepository;
import udpm.hn.server.repository.TinNhanAnhRepository;
import udpm.hn.server.repository.TinNhanRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class NhanTinServiceImpl implements NhanTinService {

    private final TinNhanRepository tinNhanRepository;
    private final PhienChatAiRepository phienChatAiRepository;
    private final TinNhanAiRepository tinNhanAiRepository;
    private final TinNhanAnhRepository tinNhanAnhRepository;
    private final PhienChatRepository phienChatRepository;
    private final PhanCongChatRepository phanCongChatRepository;
    private final NhanVienRepository nhanVienRepository;
    private final KhachHangRepository khachHangRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public ResponseObject<TinNhanResponse> sendMessage(SendMessageRequest request) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findById(request.getPhienChatId());
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiên chat không tồn tại");
        }

        PhienChat phienChat = phienChatOpt.get();

        EntityLoaiNguoiGui loaiNguoiGui = EntityLoaiNguoiGui.KHACH_HANG;
        Optional<NhanVien> nhanVienOpt = nhanVienRepository.findById(request.getNguoiGuiId());

        if (nhanVienOpt.isPresent()) {
            loaiNguoiGui = EntityLoaiNguoiGui.NHAN_VIEN;
            Optional<PhanCongChat> phanCongChatOpt = phanCongChatRepository.findByPhienChatId(phienChat.getId());
            if (phanCongChatOpt.isEmpty()) {
                 return new ResponseObject<>(null, HttpStatus.FORBIDDEN, "Phiên chat chưa được tiếp nhận, bạn không thể gửi tin nhắn");
            }
            if (!phanCongChatOpt.get().getNhanVien().getId().equals(request.getNguoiGuiId())) {
                 return new ResponseObject<>(null, HttpStatus.FORBIDDEN, "Bạn không được phép gửi tin nhắn trong phiên chat này");
            }
        }

        TinNhan tinNhan = TinNhan.builder()
                .phienChat(phienChat)
                .nguoiGuiId(request.getNguoiGuiId())
                .loaiNguoiGui(loaiNguoiGui)
                .noiDung(request.getNoiDung())
                .trangThaiTinNhan(EntityTrangThaiTinNhan.DA_GUI)
                .build();

        tinNhan = tinNhanRepository.save(tinNhan);

        // Luu anh dinh kem (neu co), loai bo url trung lap bang HashSet
        List<String> anhUrls = new ArrayList<>();
        if (request.getAnhUrls() != null && !request.getAnhUrls().isEmpty()) {
            Set<String> uniqueUrls = new HashSet<>(request.getAnhUrls());
            List<String> listUniqueUrls = new ArrayList<>(uniqueUrls);
            for (int i = 0; i < listUniqueUrls.size(); i++) {
                String url = listUniqueUrls.get(i);
                TinNhanAnh tinNhanAnh = TinNhanAnh.builder()
                        .loaiFile(EntityLoaiFile.IMAGE)
                        .duongDanFile(url)
                        .thuThu(i)
                        .tinNhan(tinNhan)
                        .build();
                tinNhanAnhRepository.save(tinNhanAnh);
                anhUrls.add(url);
            }
        }

        phienChat.setLanCuoiHoatDong(System.currentTimeMillis());
        phienChatRepository.save(phienChat);

        TinNhanResponse responseData = TinNhanResponse.builder()
                .id(tinNhan.getId())
                .nguoiGuiId(tinNhan.getNguoiGuiId())
                .loaiNguoiGui(tinNhan.getLoaiNguoiGui())
                .noiDung(tinNhan.getNoiDung())
                .thoiGianGui(tinNhan.getNgayTao())
                .trangThai(tinNhan.getTrangThaiTinNhan())
                .anhUrls(anhUrls)
                .build();

        // 1. Broadcast tin nhan den topic cua phien chat
        messagingTemplate.convertAndSend(
                "/topic/phien-chat/" + request.getPhienChatId(),
                responseData
        );

        // 2. Notify nhan vien phu trach voi so tin nhan chua doc (realtime badge)
        Optional<PhanCongChat> phanCongChatOpt = phanCongChatRepository.findByPhienChatId(request.getPhienChatId());
        if (phanCongChatOpt.isPresent()) {
            String nhanVienId = phanCongChatOpt.get().getNhanVien().getId();
            long unreadCount = tinNhanRepository.countByPhienChatIdAndTrangThaiTinNhanAndNguoiGuiIdNot(
                    request.getPhienChatId(),
                    EntityTrangThaiTinNhan.DA_GUI,
                    nhanVienId
            );
            Map<String, Object> notification = new HashMap<>();
            notification.put("phienChatId", request.getPhienChatId());
            notification.put("soTinNhanChuaDoc", unreadCount);
            messagingTemplate.convertAndSend("/topic/nhan-vien/" + nhanVienId, notification);
        } else {
            // Phien chat chua duoc nhan vien nhan -> broadcast cho tat ca nhan vien tab "Chua nhan"
            long unreadCountForUnassigned = tinNhanRepository.countByPhienChatIdAndTrangThaiTinNhan(
                    request.getPhienChatId(),
                    EntityTrangThaiTinNhan.DA_GUI
            );
            Map<String, Object> notification = new HashMap<>();
            notification.put("phienChatId", request.getPhienChatId());
            notification.put("soTinNhanChuaDoc", unreadCountForUnassigned);
            messagingTemplate.convertAndSend("/topic/phien-chat-chua-nhan", notification);

            // Phien chat chua duoc nhan vien nhan -> broadcast cho danh sach chua nhan tu nhan vien (neu loai la nhan vien)
            if (EntityLoaiPhienChat.NHAN_VIEN.equals(phienChat.getLoaiPhienChat())) {
                messagingTemplate.convertAndSend("/topic/phien-chat-chua-nhan-tu-nhan-vien", notification);
            }
        }

        if (EntityLoaiPhienChat.AI.equals(phienChat.getLoaiPhienChat()) && EntityLoaiNguoiGui.KHACH_HANG.equals(loaiNguoiGui)) {
            this.callAIAndRespond(phienChat, request.getNoiDung());
        }

        return new ResponseObject<>(responseData, HttpStatus.OK, "Gui tin nhan thanh cong");
    }

    @Override
    public ResponseObject<List<TinNhanResponse>> getMessagesByPhienChatID(String phienChatID) {
        List<TinNhan> tinNhans = tinNhanRepository.findByPhienChatIdOrderByNgayTaoAsc(phienChatID);
        List<TinNhanResponse> responseData = tinNhans.stream().map(tinNhan -> {
            List<String> anhUrls = tinNhanAnhRepository.findByTinNhanIdOrderByThuThuAsc(tinNhan.getId())
                    .stream().map(TinNhanAnh::getDuongDanFile).collect(Collectors.toList());
            return TinNhanResponse.builder()
                    .id(tinNhan.getId())
                    .nguoiGuiId(tinNhan.getNguoiGuiId())
                    .loaiNguoiGui(tinNhan.getLoaiNguoiGui())
                    .noiDung(tinNhan.getNoiDung())
                    .thoiGianGui(tinNhan.getNgayTao())
                    .trangThai(tinNhan.getTrangThaiTinNhan())
                    .anhUrls(anhUrls)
                    .build();
        }).collect(Collectors.toList());
        return new ResponseObject<>(responseData, HttpStatus.OK, "Lay danh sach tin nhan thanh cong");
    }

    @Override
    public ResponseObject<Void> nhanPhienChat(NhanPhienChatRequest request) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findById(request.getPhienChatId());
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiên chat không tồn tại");
        }

        Optional<NhanVien> nhanVienOpt = nhanVienRepository.findById(request.getNhanVienId());
        if (nhanVienOpt.isEmpty()) {
             return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Nhân viên không tồn tại");
        }

        Optional<PhanCongChat> phanCongChatOpt = phanCongChatRepository.findByPhienChatId(request.getPhienChatId());
        if (phanCongChatOpt.isPresent()) {
             return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Phiên chat này đã được nhân viên khác nhận");
        }

        PhanCongChat phanCongChat = PhanCongChat.builder()
                .phienChat(phienChatOpt.get())
                .nhanVien(nhanVienOpt.get())
                .thoiGianPhanCong(LocalDateTime.now())
                .build();

        phanCongChatRepository.save(phanCongChat);

        // Cập nhật trạng thái phiên chat thành DANG_HOAT_DONG
        PhienChat phienChat = phienChatOpt.get();
        phienChat.setTrangThaiPhienChat(EntityTrangThaiPhienChat.DANG_HOAT_DONG);
        phienChatRepository.save(phienChat);

        // Notify client about DANG_HOAT_DONG
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "DANG_HOAT_DONG");
        notification.put("phienChatId", request.getPhienChatId());
        notification.put("nhanVienId", request.getNhanVienId());
        messagingTemplate.convertAndSend("/topic/phien-chat/" + request.getPhienChatId() + "/status", notification);

        return new ResponseObject<Void>().success("Nhận phiên chat thành công");
    }

    @Override
    public ResponseObject<List<PhienChatResponse>> getPhienChatForNhanVien(String nhanVienId) {
        List<PhienChatResponse> result = phienChatRepository.getPhienChatForNhanVien(nhanVienId);
        result.forEach(pc -> {
            long unreadCount = tinNhanRepository.countByPhienChatIdAndTrangThaiTinNhanAndNguoiGuiIdNot(pc.getId(), EntityTrangThaiTinNhan.DA_GUI, nhanVienId);
            pc.setSoTinNhanChuaDoc(unreadCount);
        });
        return new ResponseObject<>(result, HttpStatus.OK, "Lấy danh sách phiên chat thành công");
    }

    @Override
    public ResponseObject<Void> markAsRead(MarkAsReadRequest request) {
        List<TinNhan> unreadMessages = tinNhanRepository.findByPhienChatIdAndNguoiGuiIdNotAndTrangThaiTinNhan(
                request.getPhienChatId(),
                request.getNguoiDocId(),
                EntityTrangThaiTinNhan.DA_GUI
        );

        unreadMessages.forEach(message -> message.setTrangThaiTinNhan(EntityTrangThaiTinNhan.DA_XEM));
        tinNhanRepository.saveAll(unreadMessages);

        // Notify client about DA_XEM
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "MARK_AS_READ");
        notification.put("phienChatId", request.getPhienChatId());
        notification.put("nguoiDocId", request.getNguoiDocId());
        messagingTemplate.convertAndSend("/topic/phien-chat/" + request.getPhienChatId() + "/status", notification);

        return new ResponseObject<Void>().success("Đánh dấu đã đọc thành công");
    }

    @Override
    public ResponseObject<PhienChatResponse> taoPhienChat(TaoPhienChatRequest request) {
        // Kiểm tra xem khách hàng đã có phiên chat đang hoạt động chưa
        if (request.getKhachHangId() != null) {
            Optional<PhienChat> existingChat = phienChatRepository.findByKhachHangIdAndTrangThaiPhienChat(
                    request.getKhachHangId(), EntityTrangThaiPhienChat.DANG_CHO);
            if (existingChat.isPresent()) {
                PhienChat pc = existingChat.get();
                PhienChatResponse response = new PhienChatResponse(pc.getId(), pc.getTenKhachHang(), pc.getAnhKhachHang(), pc.getLanCuoiHoatDong(), 0L, pc.getLoaiPhienChat());
                return new ResponseObject<>(response, HttpStatus.OK, "Phiên chat đã tồn tại");
            }

            Optional<PhienChat> existingActive = phienChatRepository.findByKhachHangIdAndTrangThaiPhienChat(
                    request.getKhachHangId(), EntityTrangThaiPhienChat.DANG_HOAT_DONG);
            if (existingActive.isPresent()) {
                PhienChat pc = existingActive.get();
                PhienChatResponse response = new PhienChatResponse(pc.getId(), pc.getTenKhachHang(), pc.getAnhKhachHang(), pc.getLanCuoiHoatDong(), 0L, pc.getLoaiPhienChat());
                return new ResponseObject<>(response, HttpStatus.OK, "Phiên chat đã tồn tại");
            }
        }

        KhachHang khachHang = null;
        if (request.getKhachHangId() != null) {
            khachHang = khachHangRepository.findById(request.getKhachHangId()).orElse(null);
        }

        EntityLoaiPhienChat loai = EntityLoaiPhienChat.NHAN_VIEN;
        EntityTrangThaiPhienChat trangThai = EntityTrangThaiPhienChat.DANG_CHO;
        if ("AI".equalsIgnoreCase(request.getLoaiPhienChat())) {
            loai = EntityLoaiPhienChat.AI;
            trangThai = EntityTrangThaiPhienChat.DANG_HOAT_DONG;
        }

        PhienChat phienChat = PhienChat.builder()
                .tenKhachHang(request.getTenKhachHang() != null ? request.getTenKhachHang() : (khachHang != null ? khachHang.getHoVaTen() : "Khách vãng lai"))
                .anhKhachHang(request.getAnhKhachHang() != null ? request.getAnhKhachHang() : (khachHang != null ? khachHang.getAnhKhachHang() : null))
                .loaiPhienChat(loai)
                .thoiGianBatDau(LocalDateTime.now())
                .lanCuoiHoatDong(System.currentTimeMillis())
                .trangThaiPhienChat(trangThai)
                .khachHang(khachHang)
                .build();

        phienChat = phienChatRepository.save(phienChat);

        PhienChatResponse response = new PhienChatResponse(phienChat.getId(), phienChat.getTenKhachHang(), phienChat.getAnhKhachHang(), phienChat.getLanCuoiHoatDong(), 0L, phienChat.getLoaiPhienChat());
        return new ResponseObject<>(response, HttpStatus.OK, "Tạo phiên chat thành công");
    }

    @Override
    public ResponseObject<PhienChatResponse> getPhienChatByKhachHangId(String khachHangId) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findByKhachHangIdAndTrangThaiPhienChat(khachHangId, EntityTrangThaiPhienChat.DANG_HOAT_DONG);
        if (phienChatOpt.isEmpty()) {
            phienChatOpt = phienChatRepository.findByKhachHangIdAndTrangThaiPhienChat(khachHangId, EntityTrangThaiPhienChat.DANG_CHO);
        }
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy phiên chat");
        }
        PhienChat pc = phienChatOpt.get();
        PhienChatResponse response = new PhienChatResponse(pc.getId(), pc.getTenKhachHang(), pc.getAnhKhachHang(), pc.getLanCuoiHoatDong(), 0L, pc.getLoaiPhienChat());
        return new ResponseObject<>(response, HttpStatus.OK, "Lấy phiên chat thành công");
    }

    @Override
    public ResponseObject<List<PhienChatResponse>> getDanhSachPhienChatChuaNhan() {
        List<PhienChatResponse> result = phienChatRepository.getDanhSachPhienChatChuaNhan();
        result.forEach(pc -> {
            long unreadCount = tinNhanRepository.countByPhienChatIdAndTrangThaiTinNhan(pc.getId(), EntityTrangThaiTinNhan.DA_GUI);
            pc.setSoTinNhanChuaDoc(unreadCount);
        });
        return new ResponseObject<>(result, HttpStatus.OK, "Lấy danh sách phiên chat chưa nhận thành công");
    }

    @Override
    public ResponseObject<List<PhienChatResponse>> getDanhSachPhienChatChuaNhanTuNhanVien() {
        List<PhienChatResponse> result = phienChatRepository.getDanhSachPhienChatChuaNhanTuNhanVien();
        result.forEach(pc -> {
            long unreadCount = tinNhanRepository.countByPhienChatIdAndTrangThaiTinNhan(pc.getId(), EntityTrangThaiTinNhan.DA_GUI);
            pc.setSoTinNhanChuaDoc(unreadCount);
        });
        return new ResponseObject<>(result, HttpStatus.OK, "Lấy danh sách phiên chat chưa nhận thành công");
    }

    @Override
    public ResponseObject<PhienChatResponse> getPhienChatById(String phienChatId) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findById(phienChatId);
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy phiên chat");
        }
        PhienChat pc = phienChatOpt.get();
        PhienChatResponse response = new PhienChatResponse(
            pc.getId(), 
            pc.getTenKhachHang(), 
            pc.getAnhKhachHang(), 
            pc.getLanCuoiHoatDong(), 
            0L, 
            pc.getLoaiPhienChat()
        );
        return new ResponseObject<>(response, HttpStatus.OK, "Lấy phiên chat thành công");
    }

    @Override
    public ResponseObject<Void> chuyenSangNhanVien(String phienChatId) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findById(phienChatId);
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiên chat không tồn tại");
        }
        PhienChat phienChat = phienChatOpt.get();
        
        phienChat.setLoaiPhienChat(EntityLoaiPhienChat.NHAN_VIEN);
        phienChat.setTrangThaiPhienChat(EntityTrangThaiPhienChat.DANG_CHO);
        phienChat.setLanCuoiHoatDong(System.currentTimeMillis());
        phienChatRepository.save(phienChat);
        
        TinNhan tinNhan = TinNhan.builder()
                .phienChat(phienChat)
                .nguoiGuiId("SYSTEM")
                .loaiNguoiGui(EntityLoaiNguoiGui.NHAN_VIEN)
                .noiDung("Hệ thống chuyển cuộc trò chuyện sang nhân viên tư vấn.")
                .trangThaiTinNhan(EntityTrangThaiTinNhan.DA_GUI)
                .build();
        tinNhanRepository.save(tinNhan);
        
        TinNhanResponse responseData = TinNhanResponse.builder()
                .id(tinNhan.getId())
                .nguoiGuiId(tinNhan.getNguoiGuiId())
                .loaiNguoiGui(tinNhan.getLoaiNguoiGui())
                .noiDung(tinNhan.getNoiDung())
                .thoiGianGui(tinNhan.getNgayTao())
                .trangThai(tinNhan.getTrangThaiTinNhan())
                .anhUrls(new ArrayList<>())
                .build();
        messagingTemplate.convertAndSend("/topic/phien-chat/" + phienChatId, responseData);
        
        Map<String, Object> statusNotification = new HashMap<>();
        statusNotification.put("type", "SWITCH_TO_STAFF");
        statusNotification.put("phienChatId", phienChatId);
        messagingTemplate.convertAndSend("/topic/phien-chat/" + phienChatId + "/status", statusNotification);
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("phienChatId", phienChatId);
        notification.put("soTinNhanChuaDoc", 1L);
        messagingTemplate.convertAndSend("/topic/phien-chat-chua-nhan", notification);
        messagingTemplate.convertAndSend("/topic/phien-chat-chua-nhan-tu-nhan-vien", notification);
        
        return new ResponseObject<Void>().success("Chuyển sang nhân viên thành công");
    }

    private void callAIAndRespond(PhienChat phienChat, String userMessage) {
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(800);

                List<TinNhan> dbMessages = tinNhanRepository.findByPhienChatIdOrderByNgayTaoAsc(phienChat.getId());

                RestTemplate restTemplate = new RestTemplate();

                Map<String, Object> body = new HashMap<>();
                body.put("message", userMessage);

                List<Map<String, String>> history = new ArrayList<>();
                for (TinNhan msg : dbMessages) {
                    if (msg.getNoiDung().equals(userMessage)) {
                        continue;
                    }
                    Map<String, String> histItem = new HashMap<>();
                    String role = msg.getLoaiNguoiGui() == EntityLoaiNguoiGui.KHACH_HANG ? "user" : "model";
                    histItem.put("role", role);
                    histItem.put("content", msg.getNoiDung());
                    history.add(histItem);
                }
                body.put("history", history);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

                String aiUrl = "http://localhost:5005/api/chat";

                ResponseEntity<Map> response = restTemplate.exchange(aiUrl, HttpMethod.POST, entity, Map.class);

                String aiResponseText = "Hệ thống AI đang bận hoặc chưa khởi động. Bạn có thể nhấn 'Gặp nhân viên' để được hỗ trợ trực tiếp.";
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    aiResponseText = (String) response.getBody().get("response");
                }

                TinNhan tinNhanAi = TinNhan.builder()
                        .phienChat(phienChat)
                        .nguoiGuiId("AI")
                        .loaiNguoiGui(EntityLoaiNguoiGui.AI)
                        .noiDung(aiResponseText)
                        .trangThaiTinNhan(EntityTrangThaiTinNhan.DA_GUI)
                        .build();

                tinNhanAi = tinNhanRepository.save(tinNhanAi);

                phienChat.setLanCuoiHoatDong(System.currentTimeMillis());
                phienChatRepository.save(phienChat);

                TinNhanResponse responseData = TinNhanResponse.builder()
                        .id(tinNhanAi.getId())
                        .nguoiGuiId(tinNhanAi.getNguoiGuiId())
                        .loaiNguoiGui(tinNhanAi.getLoaiNguoiGui())
                        .noiDung(tinNhanAi.getNoiDung())
                        .thoiGianGui(tinNhanAi.getNgayTao())
                        .trangThai(tinNhanAi.getTrangThaiTinNhan())
                        .anhUrls(new ArrayList<>())
                        .build();

                messagingTemplate.convertAndSend(
                        "/topic/phien-chat/" + phienChat.getId(),
                        responseData
                );

            } catch (Exception e) {
                try {
                    java.io.FileWriter fw = new java.io.FileWriter("/Users/leduchoa/code/datn/Server/ai_error.log", true);
                    java.io.PrintWriter pw = new java.io.PrintWriter(fw);
                    pw.println("--- ERROR IN callAIAndRespond ---");
                    e.printStackTrace(pw);
                    pw.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                System.err.println("Error calling Python AI service: " + e.getMessage());
                try {
                    TinNhan tinNhanAiFallback = TinNhan.builder()
                            .phienChat(phienChat)
                            .nguoiGuiId("AI")
                            .loaiNguoiGui(EntityLoaiNguoiGui.AI)
                            .noiDung("Hệ thống AI đang bận hoặc chưa khởi động. Bạn có thể nhấn 'Gặp nhân viên' để được hỗ trợ trực tiếp.")
                            .trangThaiTinNhan(EntityTrangThaiTinNhan.DA_GUI)
                            .build();
                    tinNhanAiFallback = tinNhanRepository.save(tinNhanAiFallback);

                    TinNhanResponse responseData = TinNhanResponse.builder()
                            .id(tinNhanAiFallback.getId())
                            .nguoiGuiId(tinNhanAiFallback.getNguoiGuiId())
                            .loaiNguoiGui(tinNhanAiFallback.getLoaiNguoiGui())
                            .noiDung(tinNhanAiFallback.getNoiDung())
                            .thoiGianGui(tinNhanAiFallback.getNgayTao())
                            .trangThai(tinNhanAiFallback.getTrangThaiTinNhan())
                            .anhUrls(new ArrayList<>())
                            .build();

                    messagingTemplate.convertAndSend(
                            "/topic/phien-chat/" + phienChat.getId(),
                            responseData
                    );
                } catch (Exception ex) {
                    System.err.println("Fallback broadcast error: " + ex.getMessage());
                }
            }
        });
    }

    @Override
    public ResponseObject<PhienChatResponse> getPhienChatAiByKhachHangId(String khachHangId) {
        List<PhienChatAi> sessions = phienChatAiRepository.findByKhachHangIdOrderByLanCuoiHoatDongDesc(khachHangId);
        if (sessions.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy phiên chat AI");
        }
        PhienChatAi pc = sessions.get(0);
        PhienChatResponse response = new PhienChatResponse(
            pc.getId(), 
            pc.getTenPhienChat(), 
            pc.getKhachHang() != null ? pc.getKhachHang().getAnhKhachHang() : null, 
            pc.getLanCuoiHoatDong(), 
            0L
        );
        return new ResponseObject<>(response, HttpStatus.OK, "Lấy phiên chat AI thành công");
    }

    @Override
    public ResponseObject<PhienChatResponse> taoPhienChatAi(TaoPhienChatRequest request) {
        KhachHang khachHang = null;
        if (request.getKhachHangId() != null) {
            khachHang = khachHangRepository.findById(request.getKhachHangId()).orElse(null);
        }
        PhienChatAi phienChat = PhienChatAi.builder()
                .tenPhienChat(request.getTenKhachHang() != null ? request.getTenKhachHang() : (khachHang != null ? khachHang.getHoVaTen() : "Khách vãng lai"))
                .lanCuoiHoatDong(System.currentTimeMillis())
                .khachHang(khachHang)
                .build();
        phienChat = phienChatAiRepository.save(phienChat);
        PhienChatResponse response = new PhienChatResponse(
            phienChat.getId(), 
            phienChat.getTenPhienChat(), 
            khachHang != null ? khachHang.getAnhKhachHang() : null, 
            phienChat.getLanCuoiHoatDong(), 
            0L
        );
        return new ResponseObject<>(response, HttpStatus.OK, "Tạo phiên chat AI thành công");
    }

    @Override
    public ResponseObject<List<TinNhanResponse>> getMessagesByPhienChatAiID(String phienChatAiId) {
        List<TinNhanAi> tinNhans = tinNhanAiRepository.findByPhienChatAiIdOrderByNgayTaoAsc(phienChatAiId);
        List<TinNhanResponse> responseData = tinNhans.stream().map(tinNhan -> {
            return TinNhanResponse.builder()
                    .id(tinNhan.getId())
                    .nguoiGuiId(tinNhan.getLoaiNguoiGui() == EntityLoaiNguoiGui.AI ? "AI" : (tinNhan.getPhienChatAi().getKhachHang() != null ? tinNhan.getPhienChatAi().getKhachHang().getId() : "GUEST"))
                    .loaiNguoiGui(tinNhan.getLoaiNguoiGui())
                    .noiDung(tinNhan.getNoiDung())
                    .thoiGianGui(tinNhan.getNgayTao())
                    .trangThai(EntityTrangThaiTinNhan.DA_GUI)
                    .anhUrls(new ArrayList<>())
                    .build();
        }).collect(Collectors.toList());
        return new ResponseObject<>(responseData, HttpStatus.OK, "Lấy danh sách tin nhắn AI thành công");
    }

    @Override
    public ResponseObject<TinNhanResponse> sendAiMessage(SendMessageRequest request) {
        Optional<PhienChatAi> phienChatOpt = phienChatAiRepository.findById(request.getPhienChatId());
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiên chat AI không tồn tại");
        }
        PhienChatAi phienChat = phienChatOpt.get();

        TinNhanAi tinNhan = TinNhanAi.builder()
                .phienChatAi(phienChat)
                .loaiNguoiGui(EntityLoaiNguoiGui.KHACH_HANG)
                .noiDung(request.getNoiDung())
                .build();
        tinNhan = tinNhanAiRepository.save(tinNhan);

        phienChat.setLanCuoiHoatDong(System.currentTimeMillis());
        phienChatAiRepository.save(phienChat);

        TinNhanResponse responseData = TinNhanResponse.builder()
                .id(tinNhan.getId())
                .nguoiGuiId(request.getNguoiGuiId())
                .loaiNguoiGui(EntityLoaiNguoiGui.KHACH_HANG)
                .noiDung(tinNhan.getNoiDung())
                .thoiGianGui(tinNhan.getNgayTao())
                .trangThai(EntityTrangThaiTinNhan.DA_GUI)
                .anhUrls(new ArrayList<>())
                .build();

        // Broadcast user message to AI socket topic
        messagingTemplate.convertAndSend(
                "/topic/phien-chat-ai/" + request.getPhienChatId(),
                responseData
        );

        // Async call to Python AI Service
        this.callAIAndRespondAi(phienChat, request.getNoiDung());

        return new ResponseObject<>(responseData, HttpStatus.OK, "Gửi tin nhắn AI thành công");
    }

    private void callAIAndRespondAi(PhienChatAi phienChat, String userMessage) {
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(800);
                List<TinNhanAi> dbMessages = tinNhanAiRepository.findByPhienChatAiIdOrderByNgayTaoAsc(phienChat.getId());
                RestTemplate restTemplate = new RestTemplate();
                Map<String, Object> body = new HashMap<>();
                body.put("message", userMessage);

                List<Map<String, String>> history = new ArrayList<>();
                for (TinNhanAi msg : dbMessages) {
                    if (msg.getNoiDung().equals(userMessage)) {
                        continue;
                    }
                    Map<String, String> histItem = new HashMap<>();
                    String role = msg.getLoaiNguoiGui() == EntityLoaiNguoiGui.KHACH_HANG ? "user" : "model";
                    histItem.put("role", role);
                    histItem.put("content", msg.getNoiDung());
                    history.add(histItem);
                }
                body.put("history", history);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

                String aiUrl = "http://localhost:5005/api/chat";
                ResponseEntity<Map> response = restTemplate.exchange(aiUrl, HttpMethod.POST, entity, Map.class);

                String aiResponseText = "Hệ thống AI đang bận hoặc chưa khởi động. Bạn có thể chuyển sang chat với Nhân viên.";
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    aiResponseText = (String) response.getBody().get("response");
                }

                TinNhanAi tinNhanAi = TinNhanAi.builder()
                        .phienChatAi(phienChat)
                        .loaiNguoiGui(EntityLoaiNguoiGui.AI)
                        .noiDung(aiResponseText)
                        .build();
                tinNhanAi = tinNhanAiRepository.save(tinNhanAi);

                phienChat.setLanCuoiHoatDong(System.currentTimeMillis());
                phienChatAiRepository.save(phienChat);

                TinNhanResponse responseData = TinNhanResponse.builder()
                        .id(tinNhanAi.getId())
                        .nguoiGuiId("AI")
                        .loaiNguoiGui(EntityLoaiNguoiGui.AI)
                        .noiDung(tinNhanAi.getNoiDung())
                        .thoiGianGui(tinNhanAi.getNgayTao())
                        .trangThai(EntityTrangThaiTinNhan.DA_GUI)
                        .anhUrls(new ArrayList<>())
                        .build();

                messagingTemplate.convertAndSend(
                        "/topic/phien-chat-ai/" + phienChat.getId(),
                        responseData
                );
            } catch (Exception e) {
                try {
                    java.io.FileWriter fw = new java.io.FileWriter("/Users/leduchoa/code/datn/Server/ai_error.log", true);
                    java.io.PrintWriter pw = new java.io.PrintWriter(fw);
                    pw.println("--- ERROR IN callAIAndRespondAi ---");
                    e.printStackTrace(pw);
                    pw.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                System.err.println("Error calling Python AI service: " + e.getMessage());
                try {
                    TinNhanAi tinNhanAiFallback = TinNhanAi.builder()
                            .phienChatAi(phienChat)
                            .loaiNguoiGui(EntityLoaiNguoiGui.AI)
                            .noiDung("Hệ thống AI đang bận hoặc chưa khởi động. Bạn có thể chuyển sang chat với Nhân viên.")
                            .build();
                    tinNhanAiFallback = tinNhanAiRepository.save(tinNhanAiFallback);

                    TinNhanResponse responseData = TinNhanResponse.builder()
                            .id(tinNhanAiFallback.getId())
                            .nguoiGuiId("AI")
                            .loaiNguoiGui(EntityLoaiNguoiGui.AI)
                            .noiDung(tinNhanAiFallback.getNoiDung())
                            .thoiGianGui(tinNhanAiFallback.getNgayTao())
                            .trangThai(EntityTrangThaiTinNhan.DA_GUI)
                            .anhUrls(new ArrayList<>())
                            .build();

                    messagingTemplate.convertAndSend(
                            "/topic/phien-chat-ai/" + phienChat.getId(),
                            responseData
                    );
                } catch (Exception ex) {
                    System.err.println("Fallback broadcast error: " + ex.getMessage());
                }
            }
        });
    }
}
