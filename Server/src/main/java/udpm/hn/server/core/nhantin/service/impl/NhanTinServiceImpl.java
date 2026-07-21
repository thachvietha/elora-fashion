package udpm.hn.server.core.nhantin.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.nhantin.request.MarkAsReadRequest;
import udpm.hn.server.core.nhantin.request.NhanPhienChatRequest;
import udpm.hn.server.core.nhantin.request.SendMessageRequest;
import udpm.hn.server.core.nhantin.request.TaoPhienChatRequest;
import udpm.hn.server.core.nhantin.request.DanhGiaPhienChatRequest;
import udpm.hn.server.core.nhantin.response.PhienChatResponse;
import udpm.hn.server.core.nhantin.response.TinNhanResponse;
import udpm.hn.server.core.nhantin.service.NhanTinService;
import udpm.hn.server.core.admin.lichlam.repository.ADLichLamViecRepository;
import udpm.hn.server.core.admin.sanpham.repository.ADSanPhamChiTietRepository;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.GiaoCa;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichLamViec;
import udpm.hn.server.entity.LichLamViecNhanVien;
import udpm.hn.server.entity.PhanCongChat;
import udpm.hn.server.entity.DanhGiaPhienChat;
import udpm.hn.server.entity.PhienChat;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.entity.TinNhan;
import udpm.hn.server.entity.TinNhanAnh;
import udpm.hn.server.infrastructure.constant.EntityLoaiFile;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiGui;
import udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiTinNhan;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.repository.LichLamViecNhanVienRepository;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.repository.PhanCongChatRepository;
import udpm.hn.server.repository.PhienChatRepository;
import udpm.hn.server.repository.TinNhanAnhRepository;
import udpm.hn.server.repository.TinNhanRepository;
import udpm.hn.server.repository.HoaDonRepository;
import udpm.hn.server.repository.DanhGiaPhienChatRepository;
import udpm.hn.server.repository.GiaoCaRepository;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.text.Normalizer;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional;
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

    private static final long CHAT_TIMEOUT_MILLIS = 5 * 60 * 1000L;
    private static final long LOW_STOCK_DETAIL_THRESHOLD = 5L;
    private static final String ADMIN_WEB_BASE_URL = "http://localhost:9980";
    private static final String ADMIN_COUNTER_ORDER_URL = ADMIN_WEB_BASE_URL + "/ban-hang";
    private static final String ADMIN_ORDER_DETAIL_URL_TEMPLATE = ADMIN_WEB_BASE_URL + "/hoa-don/%s";
    private static final String ADMIN_PRODUCT_DETAIL_URL_TEMPLATE = ADMIN_WEB_BASE_URL + "/san-pham/%s/chi-tiet";
    private static final String ADMIN_SHIFT_SCHEDULE_URL = ADMIN_WEB_BASE_URL + "/lich-lam-viec/lich-lam";
    private static final String ADMIN_PENDING_CHAT_URL = ADMIN_WEB_BASE_URL + "/nhan-vien-chat?tab=tiepNhan";
    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final List<EntityTrangThaiPhienChat> CLOSED_CHAT_STATUSES = List.of(
            EntityTrangThaiPhienChat.KET_THUC_DO_QUA_HAN,
            EntityTrangThaiPhienChat.HE_THONG_KET_THUC
    );

    private final TinNhanRepository tinNhanRepository;
    private final PhienChatRepository phienChatRepository;
    private final PhanCongChatRepository phanCongChatRepository;
    private final NhanVienRepository nhanVienRepository;
    private final KhachHangRepository khachHangRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final HoaDonRepository hoaDonRepository;
    private final GiaoCaRepository giaoCaRepository;
    private final DanhGiaPhienChatRepository danhGiaPhienChatRepository;
    private final ADBanHangRepository aDBanHangRepository;
    private final TinNhanAnhRepository tinNhanAnhRepository;
    private final ADSanPhamChiTietRepository adSanPhamChiTietRepository;
    private final ADLichLamViecRepository adLichLamViecRepository;
    private final LichLamViecNhanVienRepository lichLamViecNhanVienRepository;


    @Override
    public ResponseObject<TinNhanResponse> sendMessage(SendMessageRequest request) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findById(request.getPhienChatId());
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiên chat không tồn tại");
        }

        PhienChat phienChat = phienChatOpt.get();
        if (CLOSED_CHAT_STATUSES.contains(phienChat.getTrangThaiPhienChat())) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Phiên chat đã kết thúc");
        }

        EntityLoaiNguoiGui loaiNguoiGui = EntityLoaiNguoiGui.KHACH_HANG;
        Optional<NhanVien> nhanVienOpt = nhanVienRepository.findById(request.getNguoiGuiId());

        if (nhanVienOpt.isPresent() || "ADMIN".equals(request.getNguoiGuiId())) {
            loaiNguoiGui = EntityLoaiNguoiGui.NHAN_VIEN;
            if (EntityLoaiPhienChat.NHAN_VIEN.equals(phienChat.getLoaiPhienChat())) {
                Optional<PhanCongChat> phanCongChatOpt = phanCongChatRepository.findByPhienChatId(phienChat.getId());
                if (phanCongChatOpt.isEmpty()) {
                     return new ResponseObject<>(null, HttpStatus.FORBIDDEN, "Phiên chat chưa được tiếp nhận, bạn không thể gửi tin nhắn");
                }
                if (!phanCongChatOpt.get().getNhanVien().getId().equals(request.getNguoiGuiId())) {
                     return new ResponseObject<>(null, HttpStatus.FORBIDDEN, "Bạn không được phép gửi tin nhắn trong phiên chat này");
                }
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
        phienChat.setLanCuoiHoatDong(System.currentTimeMillis());
        phienChatRepository.save(phienChat);

        TinNhanResponse responseData = TinNhanResponse.builder()
                .id(tinNhan.getId())
                .nguoiGuiId(tinNhan.getNguoiGuiId())
                .loaiNguoiGui(tinNhan.getLoaiNguoiGui())
                .noiDung(tinNhan.getNoiDung())
                .thoiGianGui(tinNhan.getNgayTao())
                .trangThai(tinNhan.getTrangThaiTinNhan())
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

        // Check if user is clicking "Gặp nhân viên" or "Tiếp tục với AI"
        if (EntityLoaiPhienChat.AI.equals(phienChat.getLoaiPhienChat()) && !EntityLoaiNguoiGui.AI.equals(loaiNguoiGui)) {
            if (EntityLoaiNguoiGui.KHACH_HANG.equals(loaiNguoiGui)) {
                if (EntityTrangThaiPhienChat.CHO_XAC_NHAN_GAP_NHAN_VIEN.equals(phienChat.getTrangThaiPhienChat())) {
                    String normalizedMsg = normalizeText(request.getNoiDung());
                    if (normalizedMsg.contains("gap nhan vien")) {
                        switchToStaff(phienChat, "Yêu cầu của bạn đã được ghi nhận. Hệ thống đang kết nối với nhân viên hỗ trợ.");
                        return new ResponseObject<>(responseData, HttpStatus.OK, "Gui tin nhan thanh cong");
                    } else if (normalizedMsg.contains("tiep tuc voi ai")) {
                        phienChat.setTrangThaiPhienChat(EntityTrangThaiPhienChat.AI_DANG_HO_TRO);
                        phienChatRepository.save(phienChat);
                        saveAndBroadcastAiMessage(phienChat, "Cảm ơn bạn. Bạn cần hỗ trợ gì tiếp ạ?");
                        return new ResponseObject<>(responseData, HttpStatus.OK, "Gui tin nhan thanh cong");
                    }
                }
                if (isUrgentStaffRequest(request.getNoiDung())) {
                    switchToStaff(phienChat, "Mình sẽ chuyển cuộc trò chuyện đến nhân viên để hỗ trợ bạn tốt hơn.");
                    return new ResponseObject<>(responseData, HttpStatus.OK, "Gui tin nhan thanh cong");
                }
                if (isTalkToAgentRequest(request.getNoiDung())) {
                    phienChat.setTrangThaiPhienChat(EntityTrangThaiPhienChat.CHO_XAC_NHAN_GAP_NHAN_VIEN);
                    phienChatRepository.save(phienChat);
                    saveAndBroadcastAiMessage(
                            phienChat,
                            "Bạn có muốn kết nối với nhân viên hỗ trợ không?"
                    );
                    return new ResponseObject<>(responseData, HttpStatus.OK, "Gui tin nhan thanh cong");
                }
            }
            this.callAIAndRespond(phienChat, request.getNoiDung(), loaiNguoiGui, request.getNguoiGuiId());
        }

        return new ResponseObject<>(responseData, HttpStatus.OK, "Gui tin nhan thanh cong");
    }

    @Override
    public ResponseObject<List<TinNhanResponse>> getMessagesByPhienChatID(String phienChatID) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findById(phienChatID);
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiên chat không tồn tại");
        }

        List<TinNhan> tinNhans = tinNhanRepository.findByPhienChatIdOrderByNgayTaoAsc(phienChatID);
        List<TinNhanResponse> responseData = tinNhans.stream().map(tinNhan -> {
            return TinNhanResponse.builder()
                    .id(tinNhan.getId())
                    .nguoiGuiId(tinNhan.getNguoiGuiId())
                    .loaiNguoiGui(tinNhan.getLoaiNguoiGui())
                    .noiDung(tinNhan.getNoiDung())
                    .thoiGianGui(tinNhan.getNgayTao())
                    .trangThai(tinNhan.getTrangThaiTinNhan())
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

        // Cập nhật trạng thái phiên chat thành NHAN_VIEN_DANG_HO_TRO
        PhienChat phienChat = phienChatOpt.get();
        phienChat.setTrangThaiPhienChat(EntityTrangThaiPhienChat.NHAN_VIEN_DANG_HO_TRO);
        phienChatRepository.save(phienChat);

        // Notify client about AGENT_SUPPORTING
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "AGENT_SUPPORTING");
        notification.put("phienChatId", request.getPhienChatId());
        notification.put("nhanVienId", request.getNhanVienId());
        notification.put("nhanVienName", nhanVienOpt.get().getHoVaTen());
        notification.put("nhanVienAvatar", nhanVienOpt.get().getAnhNhanVien());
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
    public ResponseObject<List<PhienChatResponse>> getClosedPhienChatForNhanVien(String nhanVienId) {
        List<PhienChatResponse> result = phienChatRepository.getClosedPhienChatForNhanVien(nhanVienId);
        result.forEach(pc -> {
            long unreadCount = tinNhanRepository.countByPhienChatIdAndTrangThaiTinNhanAndNguoiGuiIdNot(pc.getId(), EntityTrangThaiTinNhan.DA_GUI, nhanVienId);
            pc.setSoTinNhanChuaDoc(unreadCount);
        });
        return new ResponseObject<>(result, HttpStatus.OK, "Lấy danh sách phiên chat đã đóng thành công");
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
        EntityLoaiPhienChat loai = EntityLoaiPhienChat.NHAN_VIEN;
        EntityTrangThaiPhienChat trangThai = EntityTrangThaiPhienChat.DANG_CHO_NHAN_VIEN;
        if ("AI".equalsIgnoreCase(request.getLoaiPhienChat())) {
            loai = EntityLoaiPhienChat.AI;
            trangThai = EntityTrangThaiPhienChat.AI_DANG_HO_TRO;
        }

        // Kiểm tra xem khách hàng đã có phiên chat đang hoạt động chưa
        if (request.getKhachHangId() != null) {
            Optional<PhienChat> existingChat = phienChatRepository.findByKhachHangIdAndLoaiPhienChatAndTrangThaiPhienChat(
                    request.getKhachHangId(), loai, EntityTrangThaiPhienChat.DANG_CHO_NHAN_VIEN);
            if (existingChat.isPresent()) {
                PhienChat pc = existingChat.get();
                PhienChatResponse response = new PhienChatResponse(pc.getId(), pc.getTenKhachHang(), pc.getAnhKhachHang(), pc.getLanCuoiHoatDong(), 0L, pc.getLoaiPhienChat());
                return new ResponseObject<>(response, HttpStatus.OK, "Phiên chat đã tồn tại");
            }

            Optional<PhienChat> existingActive = phienChatRepository.findByKhachHangIdAndLoaiPhienChatAndTrangThaiPhienChat(
                    request.getKhachHangId(), loai, EntityTrangThaiPhienChat.AI_DANG_HO_TRO);
            if (existingActive.isPresent()) {
                PhienChat pc = existingActive.get();
                PhienChatResponse response = new PhienChatResponse(pc.getId(), pc.getTenKhachHang(), pc.getAnhKhachHang(), pc.getLanCuoiHoatDong(), 0L, pc.getLoaiPhienChat());
                return new ResponseObject<>(response, HttpStatus.OK, "Phiên chat đã tồn tại");
            }
        }
        
        // Kiểm tra xem nhân viên đã có phiên chat đang hoạt động chưa
        if (request.getNhanVienId() != null) {
            Optional<PhienChat> existingActive = phienChatRepository.findByNhanVienIdAndLoaiPhienChatAndTrangThaiPhienChat(
                    request.getNhanVienId(), loai, EntityTrangThaiPhienChat.AI_DANG_HO_TRO);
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

        NhanVien nhanVien = null;
        if (request.getNhanVienId() != null) {
            nhanVien = nhanVienRepository.findById(request.getNhanVienId()).orElse(null);
        }

        PhienChat phienChat = PhienChat.builder()
                .tenKhachHang(request.getTenKhachHang() != null ? request.getTenKhachHang() : (khachHang != null ? khachHang.getHoVaTen() : "Khách vãng lai"))
                .anhKhachHang(request.getAnhKhachHang() != null ? request.getAnhKhachHang() : (khachHang != null ? khachHang.getAnhKhachHang() : null))
                .loaiPhienChat(loai)
                .thoiGianBatDau(LocalDateTime.now())
                .lanCuoiHoatDong(System.currentTimeMillis())
                .trangThaiPhienChat(trangThai)
                .khachHang(khachHang)
                .nhanVien(nhanVien)
                .build();

        phienChat = phienChatRepository.save(phienChat);

        PhienChatResponse response = new PhienChatResponse(phienChat.getId(), phienChat.getTenKhachHang(), phienChat.getAnhKhachHang(), phienChat.getLanCuoiHoatDong(), 0L, phienChat.getLoaiPhienChat());
        return new ResponseObject<>(response, HttpStatus.OK, "Tạo phiên chat thành công");
    }

    @Override
    public ResponseObject<PhienChatResponse> getPhienChatByKhachHangId(String khachHangId) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findByKhachHangIdAndLoaiPhienChatAndTrangThaiPhienChat(
                khachHangId, EntityLoaiPhienChat.NHAN_VIEN, EntityTrangThaiPhienChat.NHAN_VIEN_DANG_HO_TRO);
        if (phienChatOpt.isEmpty()) {
            phienChatOpt = phienChatRepository.findByKhachHangIdAndLoaiPhienChatAndTrangThaiPhienChat(
                    khachHangId, EntityLoaiPhienChat.NHAN_VIEN, EntityTrangThaiPhienChat.DANG_CHO_NHAN_VIEN);
        }
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy phiên chat");
        }
        PhienChat pc = phienChatOpt.get();
        PhienChatResponse response = new PhienChatResponse(pc.getId(), pc.getTenKhachHang(), pc.getAnhKhachHang(), pc.getLanCuoiHoatDong(), 0L, pc.getLoaiPhienChat());
        Optional<PhanCongChat> pccOpt = phanCongChatRepository.findByPhienChatId(pc.getId());
        if (pccOpt.isPresent()) {
            response.setTenNhanVien(pccOpt.get().getNhanVien().getHoVaTen());
            response.setAnhNhanVien(pccOpt.get().getNhanVien().getAnhNhanVien());
        }
        return new ResponseObject<>(response, HttpStatus.OK, "Lấy phiên chat thành công");
    }

    @Override
    public ResponseObject<List<PhienChatResponse>> getClosedPhienChatByKhachHangId(String khachHangId) {
        List<PhienChatResponse> result = phienChatRepository.getClosedPhienChatByKhachHangId(khachHangId);
        result.forEach(pc -> {
            long unreadCount = tinNhanRepository.countByPhienChatIdAndTrangThaiTinNhanAndNguoiGuiIdNot(pc.getId(), EntityTrangThaiTinNhan.DA_GUI, khachHangId);
            pc.setSoTinNhanChuaDoc(unreadCount);
        });
        return new ResponseObject<>(result, HttpStatus.OK, "Lấy danh sách phiên chat đã đóng thành công");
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
        Optional<PhanCongChat> pccOpt = phanCongChatRepository.findByPhienChatId(pc.getId());
        if (pccOpt.isPresent()) {
            response.setTenNhanVien(pccOpt.get().getNhanVien().getHoVaTen());
            response.setAnhNhanVien(pccOpt.get().getNhanVien().getAnhNhanVien());
        }
        return new ResponseObject<>(response, HttpStatus.OK, "Lấy phiên chat thành công");
    }

    @Override
    public ResponseObject<Void> chuyenSangNhanVien(String phienChatId) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findById(phienChatId);
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiên chat không tồn tại");
        }
        switchToStaff(phienChatOpt.get(), "Hệ thống chuyển cuộc trò chuyện sang nhân viên tư vấn.");
        return new ResponseObject<Void>().success("Chuyển sang nhân viên thành công");
    }

    @Override
    public ResponseObject<Void> ketThucPhienChat(String phienChatId) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findById(phienChatId);
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiên chat không tồn tại");
        }
        PhienChat pc = phienChatOpt.get();
        pc.setTrangThaiPhienChat(EntityTrangThaiPhienChat.HE_THONG_KET_THUC);
        pc.setThoiGianKetThuc(LocalDateTime.now());
        pc.setLanCuoiHoatDong(System.currentTimeMillis());
        phienChatRepository.save(pc);

        boolean canRate = canRatePhienChat(pc);

        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "SESSION_ENDED");
        notification.put("phienChatId", phienChatId);
        notification.put("canRate", canRate);
        messagingTemplate.convertAndSend("/topic/phien-chat/" + phienChatId + "/status", notification);

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("canRate", canRate);
        return new ResponseObject(responseData, HttpStatus.OK, "Kết thúc phiên chat thành công");
    }

    @Override
    public ResponseObject<Void> danhGiaPhienChat(DanhGiaPhienChatRequest request) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findById(request.getPhienChatId());
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiên chat không tồn tại");
        }
        PhienChat phienChat = phienChatOpt.get();
        if (phienChat.getKhachHang() == null) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Phiên chat này không hỗ trợ đánh giá");
        }
        if (!CLOSED_CHAT_STATUSES.contains(phienChat.getTrangThaiPhienChat())) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Chỉ được đánh giá sau khi phiên chat đã kết thúc");
        }
        if (tinNhanRepository.countByPhienChatIdAndLoaiNguoiGui(
                phienChat.getId(),
                EntityLoaiNguoiGui.KHACH_HANG
        ) == 0) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Bạn cần nhắn tin trong phiên chat trước khi đánh giá");
        }
        // Kiểm tra khách hàng đã từng đánh giá bất kỳ phiên nào chưa (1 khách = 1 lần đánh giá)
        Optional<DanhGiaPhienChat> danhGiaOpt = danhGiaPhienChatRepository.findFirstByKhachHangId(
                phienChat.getKhachHang().getId()
        );
        if (danhGiaOpt.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Khách hàng đã đánh giá rồi, mỗi khách hàng chỉ được đánh giá một lần");
        }
        DanhGiaPhienChat danhGia = DanhGiaPhienChat.builder()
                .phienChat(phienChat)
                .khachHang(phienChat.getKhachHang())
                .diemDanhGia(request.getDiemDanhGia())
                .nhanXet(request.getNhanXet())
                .ngayDanhGia(System.currentTimeMillis())
                .build();
        danhGiaPhienChatRepository.save(danhGia);
        return new ResponseObject<Void>().success("Đánh giá thành công");
    }

    @Override
    public ResponseObject<Map<String, Object>> getAdminTodaySummaryData() {
        return new ResponseObject<>(
                buildAdminTodaySummaryData(),
                HttpStatus.OK,
                "Lấy dữ liệu tóm tắt công việc hôm nay thành công"
        );
    }

    private Map<String, Object> buildAdminTodaySummaryData() {
        Map<String, Object> data = new HashMap<>();
        Map<String, Object> links = new HashMap<>();
        links.put("counterOrders", ADMIN_COUNTER_ORDER_URL);
        links.put("orders", ADMIN_WEB_BASE_URL + "/hoa-don");
        links.put("productDetails", ADMIN_WEB_BASE_URL + "/san-pham/danh-sach");
        links.put("shiftSchedules", ADMIN_SHIFT_SCHEDULE_URL);
        links.put("pendingChats", ADMIN_PENDING_CHAT_URL);
        links.put("chatSessions", ADMIN_PENDING_CHAT_URL);
        data.put("generatedAt", LocalDateTime.now(VIETNAM_ZONE).toString());
        data.put("links", links);

        List<Map<String, Object>> orders = new ArrayList<>();
        List<HoaDon> counterOrders = aDBanHangRepository.findByTrangThaiHoaDonAndTrangThai(
                EntityTrangThaiHoaDon.TAO_MOI,
                EntityStatus.ACTIVE
        );
        for (HoaDon hoaDon : counterOrders) {
            orders.add(buildOrderSummaryItem(hoaDon, "COUNTER_PENDING", ADMIN_COUNTER_ORDER_URL));
        }

        List<HoaDon> onlineIncompleteOrders = aDBanHangRepository.findOnlineIncompleteOrders(
                EntityStatus.ACTIVE,
                EntityLoaiHoaDon.TAI_QUAY,
                List.of(EntityTrangThaiHoaDon.DA_HOAN_THANH, EntityTrangThaiHoaDon.DA_HUY)
        );
        for (HoaDon hoaDon : onlineIncompleteOrders) {
            orders.add(buildOrderSummaryItem(
                    hoaDon,
                    "ONLINE_INCOMPLETE",
                    String.format(ADMIN_ORDER_DETAIL_URL_TEMPLATE, hoaDon.getId())
            ));
        }
        data.put("orders", orders);

        List<Map<String, Object>> lowStockItems = new ArrayList<>();
        List<SanPhamChiTiet> lowStockDetails = adSanPhamChiTietRepository.findLowStockDetails(
                LOW_STOCK_DETAIL_THRESHOLD,
                EntityStatus.ACTIVE
        );
        for (SanPhamChiTiet item : lowStockDetails) {
            lowStockItems.add(buildLowStockSummaryItem(item));
        }
        data.put("productVariants", lowStockItems);

        LocalDate today = LocalDate.now();
        List<Map<String, Object>> shiftSchedules = new ArrayList<>();
        List<LichLamViec> todaySchedules = adLichLamViecRepository.findByNgayLamViecBetween(today, today);
        if (todaySchedules.isEmpty()) {
            shiftSchedules.add(buildMissingTodayScheduleItem(today));
        } else {
            List<LichLamViec> schedulesWithoutEmployees = adLichLamViecRepository.findTodaySchedulesWithoutEmployees(today);
            for (LichLamViec schedule : schedulesWithoutEmployees) {
                shiftSchedules.add(buildShiftScheduleItem(schedule, "NO_EMPLOYEE_ASSIGNED", null));
            }

        List<LichLamViecNhanVien> unreceivedSchedules = lichLamViecNhanVienRepository.findUnreceivedSchedules(today, today);
        for (LichLamViecNhanVien assignment : unreceivedSchedules) {
            shiftSchedules.add(buildShiftScheduleItem(
                    assignment.getLichLamViec(),
                    "ASSIGNED_BUT_NOT_RECEIVED",
                        assignment.getNhanVien() != null ? assignment.getNhanVien().getHoVaTen() : null
                ));
            }
        }
        data.put("shiftSchedules", shiftSchedules);

        List<Map<String, Object>> pendingChats = new ArrayList<>();
        List<PhienChatResponse> pendingChatResponses = phienChatRepository.getDanhSachPhienChatChuaNhanTuNhanVien();
        for (PhienChatResponse pendingChat : pendingChatResponses) {
            long unreadCount = tinNhanRepository.countByPhienChatIdAndTrangThaiTinNhan(
                    pendingChat.getId(),
                    EntityTrangThaiTinNhan.DA_GUI
            );
            pendingChat.setSoTinNhanChuaDoc(unreadCount);
            pendingChats.add(buildPendingChatSummaryItem(pendingChat));
        }
        data.put("pendingChats", pendingChats);
        data.put("chatSessions", pendingChats);
        return data;
    }

    private Map<String, Object> buildOrderSummaryItem(HoaDon hoaDon, String summaryType, String url) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", hoaDon.getId());
        item.put("orderCode", hoaDon.getMaHoaDon() != null ? hoaDon.getMaHoaDon() : hoaDon.getId());
        item.put("status", hoaDon.getTrangThaiHoaDon() != null ? hoaDon.getTrangThaiHoaDon().name() : "");
        item.put("type", hoaDon.getLoaiHoaDon() != null ? hoaDon.getLoaiHoaDon().name() : "");
        item.put("summaryType", summaryType);
        item.put("totalAmount", hoaDon.getTongTienSauGiam());
        item.put("customerName", hoaDon.getHoVaTenKhachHang());
        item.put("url", url);
        item.put("detailUrl", url);
        return item;
    }

    private Map<String, Object> buildLowStockSummaryItem(SanPhamChiTiet item) {
        Map<String, Object> summary = new HashMap<>();
        String productId = item.getSanPham() != null ? item.getSanPham().getId() : "";
        summary.put("id", item.getId());
        summary.put("productId", productId);
        summary.put("tenSanPham", item.getSanPham() != null ? item.getSanPham().getTenSanPham() : "Sản phẩm");
        summary.put("maSanPhamChiTiet", item.getMaSanPhamChiTiet());
        summary.put("tenMauSac", item.getMauSac() != null ? item.getMauSac().getTenMauSac() : "");
        summary.put("tenKichCo", item.getKichCo() != null ? item.getKichCo().getTenKichCo() : "");
        summary.put("soLuong", item.getSoLuong());
        summary.put("availableStock", item.getSoLuong());
        summary.put("warningThreshold", LOW_STOCK_DETAIL_THRESHOLD);
        summary.put(
                "url",
                productId.isBlank()
                        ? ADMIN_WEB_BASE_URL + "/san-pham/danh-sach"
                        : String.format(ADMIN_PRODUCT_DETAIL_URL_TEMPLATE, productId)
        );
        return summary;
    }

    private Map<String, Object> buildShiftScheduleItem(LichLamViec schedule, String issueType, String employeeName) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", schedule != null ? schedule.getId() : "");
        item.put("issueType", issueType);
        item.put("status", issueType);
        item.put("date", schedule != null && schedule.getNgayLamViec() != null ? schedule.getNgayLamViec().toString() : "");
        item.put("shiftName", schedule != null && schedule.getCaLam() != null ? schedule.getCaLam().getTenCaLam() : "Ca làm");
        item.put("startTime", schedule != null && schedule.getCaLam() != null && schedule.getCaLam().getThoiGianBatDau() != null ? schedule.getCaLam().getThoiGianBatDau().toString() : "");
        item.put("endTime", schedule != null && schedule.getCaLam() != null && schedule.getCaLam().getThoiGianKetThuc() != null ? schedule.getCaLam().getThoiGianKetThuc().toString() : "");
        item.put("employeeName", employeeName);
        item.put("url", ADMIN_SHIFT_SCHEDULE_URL);
        return item;
    }

    private Map<String, Object> buildMissingTodayScheduleItem(LocalDate today) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", "");
        item.put("issueType", "NO_SCHEDULE_CREATED");
        item.put("status", "NO_SCHEDULE_CREATED");
        item.put("date", today.toString());
        item.put("shiftName", "Lịch làm việc hôm nay");
        item.put("startTime", "");
        item.put("endTime", "");
        item.put("employeeName", null);
        item.put("url", ADMIN_SHIFT_SCHEDULE_URL);
        return item;
    }

    private Map<String, Object> buildPendingChatSummaryItem(PhienChatResponse chat) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", chat.getId());
        item.put("customerName", chat.getTenKhachHang());
        item.put("tenKhachHang", chat.getTenKhachHang());
        item.put("status", "WAITING_AGENT");
        item.put("trangThai", "WAITING_AGENT");
        item.put("unreadCount", chat.getSoTinNhanChuaDoc());
        item.put("soTinNhanChuaDoc", chat.getSoTinNhanChuaDoc());
        item.put("lastActiveAt", chat.getLanCuoiHoatDong());
        item.put("lanCuoiHoatDong", chat.getLanCuoiHoatDong());
        item.put("url", ADMIN_PENDING_CHAT_URL);
        return item;
    }

    private boolean canRatePhienChat(PhienChat phienChat) {
        if (phienChat.getKhachHang() == null) {
            return false;
        }
        if (!CLOSED_CHAT_STATUSES.contains(phienChat.getTrangThaiPhienChat())) {
            return false;
        }
        boolean hasCustomerMessage = tinNhanRepository.countByPhienChatIdAndLoaiNguoiGui(
                phienChat.getId(),
                EntityLoaiNguoiGui.KHACH_HANG
        ) > 0;
        if (!hasCustomerMessage) {
            return false;
        }
        return danhGiaPhienChatRepository.findFirstByKhachHangId(phienChat.getKhachHang().getId()).isEmpty();
    }

    @Transactional
    @Scheduled(fixedDelay = 60000)
    public void autoDeleteTimeoutChats() {
        long now = System.currentTimeMillis();
        long timeoutThreshold = now - CHAT_TIMEOUT_MILLIS;
        List<PhienChat> activeChats = phienChatRepository.findByTrangThaiPhienChatNotIn(CLOSED_CHAT_STATUSES);
        List<String> timeoutChatIds = new ArrayList<>();

        for (PhienChat phienChat : activeChats) {
            if (isWaitingForStaffTimeout(phienChat, timeoutThreshold)) {
                timeoutChatIds.add(phienChat.getId());
                continue;
            }

            if (phienChat.getKhachHang() == null && phienChat.getNhanVien() != null) {
                continue;
            }

            long lastCustomerMessageAt = tinNhanRepository
                    .findFirstByPhienChatIdAndLoaiNguoiGuiOrderByNgayTaoDesc(
                            phienChat.getId(),
                            EntityLoaiNguoiGui.KHACH_HANG
                    )
                    .map(TinNhan::getNgayTao)
                    .orElse(phienChat.getLanCuoiHoatDong() != null ? phienChat.getLanCuoiHoatDong() : now);

            if (lastCustomerMessageAt > timeoutThreshold) {
                continue;
            }

            timeoutChatIds.add(phienChat.getId());
        }

        deleteTimeoutChats(timeoutChatIds);
    }

    private boolean isWaitingForStaffTimeout(PhienChat phienChat, long timeoutThreshold) {
        if (!EntityTrangThaiPhienChat.DANG_CHO_NHAN_VIEN.equals(phienChat.getTrangThaiPhienChat())) {
            return false;
        }
        if (phanCongChatRepository.findByPhienChatId(phienChat.getId()).isPresent()) {
            return false;
        }
        long waitingSince = phienChat.getLanCuoiHoatDong() != null ? phienChat.getLanCuoiHoatDong() : 0L;
        return waitingSince <= timeoutThreshold;
    }

    private void deleteTimeoutChats(List<String> phienChatIds) {
        List<String> uniquePhienChatIds = phienChatIds.stream()
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (uniquePhienChatIds.isEmpty()) {
            return;
        }

        List<String> tinNhanIds = tinNhanRepository.findByPhienChatIdIn(uniquePhienChatIds).stream()
                .map(TinNhan::getId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
        if (!tinNhanIds.isEmpty()) {
            tinNhanAnhRepository.deleteByTinNhanIdIn(tinNhanIds);
        }

        tinNhanRepository.deleteByPhienChatIdIn(uniquePhienChatIds);
        List<PhanCongChat> assignments = phanCongChatRepository.findByPhienChatIdIn(uniquePhienChatIds);
        if (!assignments.isEmpty()) {
            phanCongChatRepository.deleteAll(assignments);
        }
        phienChatRepository.deleteByIdIn(uniquePhienChatIds);

        for (String phienChatId : uniquePhienChatIds) {
            Map<String, Object> customerNotification = new HashMap<>();
            customerNotification.put("type", "SESSION_EXPIRED");
            customerNotification.put("phienChatId", phienChatId);
            customerNotification.put("canRate", false);
            customerNotification.put("deleted", true);
            messagingTemplate.convertAndSend("/topic/phien-chat/" + phienChatId + "/status", customerNotification);

            Map<String, Object> staffNotification = new HashMap<>();
            staffNotification.put("type", "CHAT_HISTORY_DELETED");
            staffNotification.put("phienChatId", phienChatId);
            staffNotification.put("deleted", true);
            messagingTemplate.convertAndSend("/topic/phien-chat/" + phienChatId + "/status", staffNotification);
        }
    }

    // Tự động gửi tóm tắt công việc cho nhân viên mỗi 30 phút
    @Scheduled(fixedDelay = 30 * 60 * 1000L)
//    @Scheduled(fixedDelay = 60_000L)
    public void autoSendProactiveSummaryToStaff() {
        List<PhienChat> activeStaffSessions = phienChatRepository.findByTrangThaiPhienChatNotIn(CLOSED_CHAT_STATUSES)
                .stream()
                .filter(pc -> pc.getNhanVien() != null && pc.getKhachHang() == null
                        && EntityLoaiPhienChat.AI.equals(pc.getLoaiPhienChat()))
                .collect(java.util.stream.Collectors.toList());

        for (PhienChat phienChat : activeStaffSessions) {
            String nhanVienId = phienChat.getNhanVien().getId();
            // Chỉ gửi nếu phiên đã có ít nhất 1 tin nhắn (tức là đang hoạt động thực sự)
            long msgCount = tinNhanRepository.countByPhienChatId(phienChat.getId());
            if (msgCount > 0) {
                sendProactiveSummary(phienChat, nhanVienId);
            }
        }
    }

    private void switchToStaff(PhienChat phienChat, String message) {
        phienChat.setLoaiPhienChat(EntityLoaiPhienChat.NHAN_VIEN);
        phienChat.setTrangThaiPhienChat(EntityTrangThaiPhienChat.DANG_CHO_NHAN_VIEN);
        phienChat.setLanCuoiHoatDong(System.currentTimeMillis());
        phienChatRepository.save(phienChat);
        
        TinNhan tinNhan = TinNhan.builder()
                .phienChat(phienChat)
                .nguoiGuiId("SYSTEM")
                .loaiNguoiGui(EntityLoaiNguoiGui.NHAN_VIEN)
                .noiDung(message)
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
                .build();
        messagingTemplate.convertAndSend("/topic/phien-chat/" + phienChat.getId(), responseData);
        
        Map<String, Object> statusNotification = new HashMap<>();
        statusNotification.put("type", "SWITCH_TO_STAFF");
        statusNotification.put("phienChatId", phienChat.getId());
        messagingTemplate.convertAndSend("/topic/phien-chat/" + phienChat.getId() + "/status", statusNotification);
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("phienChatId", phienChat.getId());
        notification.put("soTinNhanChuaDoc", 1L);
        messagingTemplate.convertAndSend("/topic/phien-chat-chua-nhan", notification);
        messagingTemplate.convertAndSend("/topic/phien-chat-chua-nhan-tu-nhan-vien", notification);
    }

    private void callAIAndRespond(PhienChat phienChat, String userMessage, EntityLoaiNguoiGui loaiNguoiGui, String nguoiGuiId) {
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(800);

                List<TinNhan> dbMessages = tinNhanRepository.findByPhienChatIdOrderByNgayTaoAsc(phienChat.getId());

                RestTemplate restTemplate = new RestTemplate();

                Map<String, Object> body = new HashMap<>();
                body.put("message", userMessage);

                Optional<NhanVien> senderNhanVienOpt = nhanVienRepository.findById(nguoiGuiId);
                String senderRole = senderNhanVienOpt
                        .map(nv -> nv.getVaiTro() != null ? nv.getVaiTro().getMaVaiTro() : null)
                        .orElse(null);
                boolean isInternalAssistant = senderRole != null
                        && ("STAFF".equalsIgnoreCase(senderRole) || "ADMIN".equalsIgnoreCase(senderRole));
                boolean isStaffAssistant = "STAFF".equalsIgnoreCase(senderRole);
                body.put("isAdmin", isInternalAssistant);

                if (isInternalAssistant) {
                    long hoaDonCho = aDBanHangRepository.countByTrangThaiHoaDonAndTrangThai(
                            EntityTrangThaiHoaDon.TAO_MOI,
                            EntityStatus.ACTIVE
                    );
                    long donHangChoXacNhan = hoaDonRepository.countByTrangThaiHoaDon(EntityTrangThaiHoaDon.CHO_XAC_NHAN);

                    StringBuilder adminContext = new StringBuilder();
                    adminContext.append("Hóa đơn chờ tại quầy đang mở: ")
                            .append(hoaDonCho)
                            .append(" hóa đơn.\n")
                            .append("Đơn hàng online chờ xác nhận (CHO_XAC_NHAN): ")
                            .append(donHangChoXacNhan)
                            .append(" đơn.");

                    if (isStaffAssistant) {
                        String shiftContext = "Ca làm hiện tại: chưa nhận ca.";
                        Optional<GiaoCa> currentGiaoCa = giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(
                                nguoiGuiId,
                                EntityTrangThaiGiaoCa.DANG_LAM
                        );
                        if (currentGiaoCa.isPresent()) {
                            GiaoCa giaoCa = currentGiaoCa.get();
                            String tenCaLam = giaoCa.getLichLamViec() != null && giaoCa.getLichLamViec().getCaLam() != null
                                    ? giaoCa.getLichLamViec().getCaLam().getTenCaLam()
                                    : "Không rõ tên ca";
                            String gioBatDau = giaoCa.getLichLamViec() != null && giaoCa.getLichLamViec().getCaLam() != null
                                    && giaoCa.getLichLamViec().getCaLam().getThoiGianBatDau() != null
                                    ? giaoCa.getLichLamViec().getCaLam().getThoiGianBatDau().toString()
                                    : "--:--";
                            String gioKetThuc = giaoCa.getLichLamViec() != null && giaoCa.getLichLamViec().getCaLam() != null
                                    && giaoCa.getLichLamViec().getCaLam().getThoiGianKetThuc() != null
                                    ? giaoCa.getLichLamViec().getCaLam().getThoiGianKetThuc().toString()
                                    : "--:--";
                            shiftContext = "Ca làm hiện tại: " + tenCaLam + " (" + gioBatDau + " - " + gioKetThuc + "), trạng thái DANG_LAM.";
                        }
                        adminContext.append("\n").append(shiftContext);
                    }

                    body.put("adminContext", adminContext.toString());
                    body.put("adminData", buildAdminTodaySummaryData());
                }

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
                boolean aiRequestedStaffTransfer = false;
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    Map responseBody = response.getBody();
                    aiResponseText = (String) responseBody.get("response");
                    Object nextStatus = responseBody.get("nextStatus");
                    Object actions = responseBody.get("actions");
                    aiRequestedStaffTransfer = "WAITING_AGENT".equals(nextStatus)
                            || (actions instanceof List && ((List<?>) actions).contains("ENQUEUE_AGENT_REQUEST"));
                }

                boolean unhandled = isUnhandledAiResponse(aiResponseText);
                int unhandledCount = countPreviousConsecutiveUnhandledResponses(dbMessages) + (unhandled ? 1 : 0);
                boolean shouldTransferToStaff = aiRequestedStaffTransfer || unhandledCount >= 3;
                if (!aiRequestedStaffTransfer && unhandled && unhandledCount == 1) {
                    aiResponseText = "Xin lỗi, mình chưa hiểu rõ ý bạn. Bạn mô tả lại theo cách khác hoặc chọn một chủ đề cụ thể như sản phẩm, size, giao hàng, đổi trả giúp mình nhé.";
                } else if (!aiRequestedStaffTransfer && unhandled && unhandledCount == 2) {
                    aiResponseText = "Mình vẫn chưa hiểu chính xác yêu cầu của bạn. Bạn có muốn mình kết nối với nhân viên hỗ trợ không?";
                    phienChat.setTrangThaiPhienChat(EntityTrangThaiPhienChat.CHO_XAC_NHAN_GAP_NHAN_VIEN);
                    shouldTransferToStaff = false; // Wait for customer confirmation
                } else if (shouldTransferToStaff) {
                    aiResponseText = "Mình sẽ chuyển cuộc trò chuyện đến nhân viên để hỗ trợ bạn tốt hơn.";
                }

                saveAndBroadcastAiMessage(phienChat, aiResponseText);

                if (shouldTransferToStaff) {
                    switchToStaff(phienChat, "Cuộc trò chuyện đã được chuyển tới nhân viên tư vấn.");
                }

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

    private TinNhanResponse saveAndBroadcastAiMessage(PhienChat phienChat, String content) {
        TinNhan tinNhanAi = TinNhan.builder()
                .phienChat(phienChat)
                .nguoiGuiId("AI")
                .loaiNguoiGui(EntityLoaiNguoiGui.AI)
                .noiDung(content)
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
                .build();

        messagingTemplate.convertAndSend(
                "/topic/phien-chat/" + phienChat.getId(),
                responseData
        );
        return responseData;
    }

    private boolean isUrgentStaffRequest(String message) {
        String normalized = normalizeText(message);
        return normalized.contains("khieu nai")
                || normalized.contains("hoan tien")
                || normalized.contains("don hang loi")
                || normalized.contains("hang loi")
                || normalized.contains("giao thieu hang")
                || normalized.contains("nhan thieu hang")
                || normalized.contains("giao cham")
                || normalized.contains("huy don")
                || normalized.contains("doi dia chi")
                || normalized.contains("doi so dien thoai")
                || normalized.contains("bi tru tien")
                || normalized.contains("thanh toan loi");
    }

    private boolean isTalkToAgentRequest(String message) {
        String normalized = normalizeText(message);
        return normalized.contains("gap nhan vien")
                || normalized.contains("gap nguoi that")
                || normalized.contains("noi chuyen voi nguoi")
                || normalized.contains("ket noi cskh")
                || normalized.contains("cskh")
                || normalized.contains("tu van vien")
                || normalized.contains("khong noi chuyen voi bot")
                || normalized.contains("bot tra loi sai")
                || normalized.contains("cho toi gap nguoi")
                || normalized.contains("can nhan vien");
    }

    private int countPreviousConsecutiveUnhandledResponses(List<TinNhan> messages) {
        int count = 0;
        for (int i = messages.size() - 1; i >= 0; i--) {
            TinNhan message = messages.get(i);
            if (EntityLoaiNguoiGui.KHACH_HANG.equals(message.getLoaiNguoiGui())) {
                continue;
            }
            if (!EntityLoaiNguoiGui.AI.equals(message.getLoaiNguoiGui())) {
                break;
            }
            if (!isUnhandledAiResponse(message.getNoiDung())) {
                break;
            }
            count++;
        }
        return count;
    }

    private int countPreviousConsecutiveTalkToAgentDeflections(List<TinNhan> messages) {
        int count = 0;
        for (int i = messages.size() - 1; i >= 0; i--) {
            TinNhan message = messages.get(i);
            if (EntityLoaiNguoiGui.KHACH_HANG.equals(message.getLoaiNguoiGui())) {
                continue;
            }
            if (!EntityLoaiNguoiGui.AI.equals(message.getLoaiNguoiGui())) {
                break;
            }
            if (!isTalkToAgentDeflectionResponse(message.getNoiDung())) {
                break;
            }
            count++;
        }
        return count;
    }

    private boolean isTalkToAgentDeflectionResponse(String response) {
        String normalized = normalizeText(response);
        return normalized.contains("minh co the ho tro ban truoc")
                || normalized.contains("minh da ghi nhan ban muon gap nhan vien");
    }

    private boolean isUnhandledAiResponse(String response) {
        String normalized = normalizeText(response);
        return normalized.contains("hien tai toi co the ho tro cac thong tin co ban")
                || normalized.contains("de duoc ho tro tot nhat")
                || normalized.contains("toi chua hieu")
                || normalized.contains("minh chua hieu")
                || normalized.contains("chua hieu chinh xac")
                || normalized.contains("he thong ai dang ban")
                || normalized.contains("chuyen sang tro chuyen voi nhan vien")
                || normalized.contains("bam nut gap nhan vien");
    }

    private String normalizeText(String text) {
        if (text == null) {
            return "";
        }
        String normalized = Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "").replace('đ', 'd').replaceAll("\\s+", " ").trim();
    }

    @Override
    public ResponseObject<PhienChatResponse> getPhienChatAiByKhachHangId(String khachHangId) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findFirstByKhachHangIdAndLoaiPhienChatAndTrangThaiPhienChatInOrderByLanCuoiHoatDongDesc(
                khachHangId,
                EntityLoaiPhienChat.AI,
                List.of(EntityTrangThaiPhienChat.AI_DANG_HO_TRO, EntityTrangThaiPhienChat.CHO_XAC_NHAN_GAP_NHAN_VIEN)
        );

        if (phienChatOpt.isEmpty()) {
            List<EntityTrangThaiPhienChat> ratableStatuses = List.of(
                EntityTrangThaiPhienChat.KET_THUC_DO_QUA_HAN,
                EntityTrangThaiPhienChat.HE_THONG_KET_THUC
            );
            phienChatOpt = phienChatRepository.findFirstByKhachHangIdAndLoaiPhienChatAndTrangThaiPhienChatInOrderByLanCuoiHoatDongDesc(
                    khachHangId,
                    EntityLoaiPhienChat.AI,
                    ratableStatuses
            );

            if (phienChatOpt.isPresent()) {
                // Kiểm tra khách hàng đã từng đánh giá bất kỳ phiên nào chưa (1 khách = 1 lần)
                PhienChat closedPhienChat = phienChatOpt.get();
                boolean isRated = danhGiaPhienChatRepository.findFirstByKhachHangId(khachHangId).isPresent();
                boolean hasCustomerMessage = tinNhanRepository.countByPhienChatIdAndLoaiNguoiGui(
                        closedPhienChat.getId(),
                        EntityLoaiNguoiGui.KHACH_HANG
                ) > 0;
                if (isRated || !hasCustomerMessage) {
                    phienChatOpt = Optional.empty();
                }
            }
        }

        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy phiên chat AI");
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
        response.setTrangThaiPhienChat(pc.getTrangThaiPhienChat());
        
        return new ResponseObject<>(response, HttpStatus.OK, "Lấy phiên chat AI thành công");
    }

    @Override
    public ResponseObject<PhienChatResponse> getPhienChatAiByNhanVienId(String nhanVienId) {
        Optional<PhienChat> phienChatOpt = phienChatRepository.findFirstByNhanVienIdAndLoaiPhienChatAndTrangThaiPhienChatInOrderByLanCuoiHoatDongDesc(
                nhanVienId,
                EntityLoaiPhienChat.AI,
                List.of(EntityTrangThaiPhienChat.AI_DANG_HO_TRO, EntityTrangThaiPhienChat.CHO_XAC_NHAN_GAP_NHAN_VIEN)
        );
        if (phienChatOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy phiên chat AI");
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
        return new ResponseObject<>(response, HttpStatus.OK, "Lấy phiên chat AI thành công");
    }

    @Override
    public ResponseObject<PhienChatResponse> taoPhienChatAi(TaoPhienChatRequest request) {
        request.setLoaiPhienChat(EntityLoaiPhienChat.AI.name());
        ResponseObject<PhienChatResponse> result = taoPhienChat(request);

        // Nếu phiên chat mới và là phiên nội bộ nhân viên thì tự động gửi tóm tắt công việc
        if (result.getData() != null && request.getNhanVienId() != null) {
            String phienChatId = result.getData().getId();
            Optional<PhienChat> phienChatOpt = phienChatRepository.findById(phienChatId);
            phienChatOpt.ifPresent(phienChat -> {
                long messageCount = tinNhanRepository.countByPhienChatId(phienChatId);
                if (messageCount == 0) {
                    // Gọi thẳng Python proactive-summary thay vì fake câu hỏi
                    sendProactiveSummary(phienChat, request.getNhanVienId());
                }
            });
        }

        return result;
    }

    private void sendProactiveSummary(PhienChat phienChat, String nhanVienId) {
        String phienChatId = phienChat.getId();
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(500);

                Map<String, Object> adminData = buildAdminTodaySummaryData();
                StringBuilder adminContext = new StringBuilder();

                // Thêm context ca làm nếu là nhân viên
                Optional<NhanVien> nhanVienOpt = nhanVienRepository.findById(nhanVienId);
                if (nhanVienOpt.isPresent()) {
                    String role = nhanVienOpt.get().getVaiTro() != null ? nhanVienOpt.get().getVaiTro().getMaVaiTro() : "";
                    if ("STAFF".equalsIgnoreCase(role)) {
                        Optional<GiaoCa> currentGiaoCa = giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(
                                nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM);
                        if (currentGiaoCa.isPresent()) {
                            GiaoCa giaoCa = currentGiaoCa.get();
                            String tenCa = giaoCa.getLichLamViec() != null && giaoCa.getLichLamViec().getCaLam() != null
                                    ? giaoCa.getLichLamViec().getCaLam().getTenCaLam() : "Không rõ";
                            String gioBD = giaoCa.getLichLamViec() != null && giaoCa.getLichLamViec().getCaLam() != null
                                    && giaoCa.getLichLamViec().getCaLam().getThoiGianBatDau() != null
                                    ? giaoCa.getLichLamViec().getCaLam().getThoiGianBatDau().toString() : "--:--";
                            String gioKT = giaoCa.getLichLamViec() != null && giaoCa.getLichLamViec().getCaLam() != null
                                    && giaoCa.getLichLamViec().getCaLam().getThoiGianKetThuc() != null
                                    ? giaoCa.getLichLamViec().getCaLam().getThoiGianKetThuc().toString() : "--:--";
                            adminContext.append("Ca làm hiện tại của nhân viên đang đăng nhập: ").append(tenCa)
                                    .append(" (").append(gioBD).append(" - ").append(gioKT).append("), trạng thái DANG_LAM.");
                        } else {
                            adminContext.append("Ca làm hiện tại của nhân viên đang đăng nhập: chưa nhận ca.");
                        }
                    }
                }

                // Gọi Python proactive-summary (không cần câu hỏi từ user)
                RestTemplate restTemplate = new RestTemplate();
                Map<String, Object> body = new HashMap<>();
                body.put("adminContext", adminContext.toString());
                body.put("adminData", adminData);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

                String proactiveUrl = "http://localhost:5005/api/chat/admin/proactive-summary";
                ResponseEntity<Map> response = restTemplate.exchange(proactiveUrl, HttpMethod.POST, entity, Map.class);

                String aiResponseText = "Xin chào! Đây là tóm tắt công việc cần xử lý hôm nay.";
                if (response.getBody() != null && response.getBody().get("response") != null) {
                    aiResponseText = response.getBody().get("response").toString();
                }

                Optional<PhienChat> activePhienChatOpt = phienChatRepository.findById(phienChatId);
                if (activePhienChatOpt.isEmpty()) {
                    return;
                }
                PhienChat activePhienChat = activePhienChatOpt.get();

                // Lưu tin nhắn AI vào DB
                TinNhan aiMessage = TinNhan.builder()
                        .phienChat(activePhienChat)
                        .nguoiGuiId("AI")
                        .loaiNguoiGui(EntityLoaiNguoiGui.AI)
                        .noiDung(aiResponseText)
                        .trangThaiTinNhan(EntityTrangThaiTinNhan.DA_GUI)
                        .build();
                aiMessage = tinNhanRepository.save(aiMessage);
                activePhienChat.setLanCuoiHoatDong(System.currentTimeMillis());
                phienChatRepository.save(activePhienChat);

                // Broadcast qua WebSocket
                TinNhanResponse wsPayload = TinNhanResponse.builder()
                        .id(aiMessage.getId())
                        .nguoiGuiId("AI")
                        .loaiNguoiGui(EntityLoaiNguoiGui.AI)
                        .noiDung(aiResponseText)
                        .thoiGianGui(aiMessage.getNgayTao())
                        .trangThai(EntityTrangThaiTinNhan.DA_GUI)
                        .build();
                messagingTemplate.convertAndSend("/topic/phien-chat/" + phienChatId, wsPayload);

            } catch (Exception e) {
                java.io.PrintWriter pw = new java.io.PrintWriter(System.err);
                pw.println("--- ERROR IN sendProactiveSummary ---");
                e.printStackTrace(pw);
                pw.flush();
            }
        });
    }

    @Override
    public ResponseObject<List<TinNhanResponse>> getMessagesByPhienChatAiID(String phienChatAiId) {
        return getMessagesByPhienChatID(phienChatAiId);
    }

    @Override
    public ResponseObject<TinNhanResponse> sendAiMessage(SendMessageRequest request) {
        return sendMessage(request);
    }
}
