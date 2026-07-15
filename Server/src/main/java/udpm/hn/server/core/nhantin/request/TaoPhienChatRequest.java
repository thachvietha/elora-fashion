package udpm.hn.server.core.nhantin.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaoPhienChatRequest {
    private String khachHangId;
    private String nhanVienId;
    private String tenKhachHang;
    private String anhKhachHang;
    private String loaiPhienChat;
}
