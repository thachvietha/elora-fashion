package udpm.hn.server.core.nhantin.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat;

@Getter
@Setter
@NoArgsConstructor
public class PhienChatResponse {
    private String id;
    private String tenKhachHang;
    private String anhKhachHang;
    private Long lanCuoiHoatDong;
    private long soTinNhanChuaDoc;
    private EntityLoaiPhienChat loaiPhienChat;
    private String tenNhanVien;
    private String anhNhanVien;
    private EntityTrangThaiPhienChat trangThaiPhienChat;

    public PhienChatResponse(String id, String tenKhachHang, String anhKhachHang, Long lanCuoiHoatDong, long soTinNhanChuaDoc) {
        this.id = id;
        this.tenKhachHang = tenKhachHang;
        this.anhKhachHang = anhKhachHang;
        this.lanCuoiHoatDong = lanCuoiHoatDong;
        this.soTinNhanChuaDoc = soTinNhanChuaDoc;
    }

    public PhienChatResponse(String id, String tenKhachHang, String anhKhachHang, Long lanCuoiHoatDong, long soTinNhanChuaDoc, EntityLoaiPhienChat loaiPhienChat) {
        this.id = id;
        this.tenKhachHang = tenKhachHang;
        this.anhKhachHang = anhKhachHang;
        this.lanCuoiHoatDong = lanCuoiHoatDong;
        this.soTinNhanChuaDoc = soTinNhanChuaDoc;
        this.loaiPhienChat = loaiPhienChat;
    }
}
