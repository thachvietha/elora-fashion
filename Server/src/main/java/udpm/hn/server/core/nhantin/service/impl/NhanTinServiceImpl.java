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
import udpm.hn.server.entity.TinNhanAnh;
import udpm.hn.server.infrastructure.constant.EntityLoaiFile;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiGui;
import udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiTinNhan;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.repository.PhanCongChatRepository;
import udpm.hn.server.repository.PhienChatRepository;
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

@Service
@RequiredArgsConstructor
public class NhanTinServiceImpl implements NhanTinService {

    private final TinNhanRepository tinNhanRepository;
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
                PhienChatResponse response = new PhienChatResponse(pc.getId(), pc.getTenKhachHang(), pc.getAnhKhachHang(), pc.getLanCuoiHoatDong(), 0L);
                return new ResponseObject<>(response, HttpStatus.OK, "Phiên chat đã tồn tại");
            }

            Optional<PhienChat> existingActive = phienChatRepository.findByKhachHangIdAndTrangThaiPhienChat(
                    request.getKhachHangId(), EntityTrangThaiPhienChat.DANG_HOAT_DONG);
            if (existingActive.isPresent()) {
                PhienChat pc = existingActive.get();
                PhienChatResponse response = new PhienChatResponse(pc.getId(), pc.getTenKhachHang(), pc.getAnhKhachHang(), pc.getLanCuoiHoatDong(), 0L);
                return new ResponseObject<>(response, HttpStatus.OK, "Phiên chat đã tồn tại");
            }
        }

        KhachHang khachHang = null;
        if (request.getKhachHangId() != null) {
            khachHang = khachHangRepository.findById(request.getKhachHangId()).orElse(null);
        }

        PhienChat phienChat = PhienChat.builder()
                .tenKhachHang(request.getTenKhachHang() != null ? request.getTenKhachHang() : (khachHang != null ? khachHang.getHoVaTen() : "Khách vãng lai"))
                .anhKhachHang(request.getAnhKhachHang() != null ? request.getAnhKhachHang() : (khachHang != null ? khachHang.getAnhKhachHang() : null))
                .loaiPhienChat(EntityLoaiPhienChat.NHAN_VIEN)
                .thoiGianBatDau(LocalDateTime.now())
                .lanCuoiHoatDong(System.currentTimeMillis())
                .trangThaiPhienChat(EntityTrangThaiPhienChat.DANG_CHO)
                .khachHang(khachHang)
                .build();

        phienChat = phienChatRepository.save(phienChat);

        PhienChatResponse response = new PhienChatResponse(phienChat.getId(), phienChat.getTenKhachHang(), phienChat.getAnhKhachHang(), phienChat.getLanCuoiHoatDong(), 0L);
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
        PhienChatResponse response = new PhienChatResponse(pc.getId(), pc.getTenKhachHang(), pc.getAnhKhachHang(), pc.getLanCuoiHoatDong(), 0L);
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
}
