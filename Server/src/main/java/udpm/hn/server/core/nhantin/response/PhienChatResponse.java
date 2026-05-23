package udpm.hn.server.core.nhantin.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PhienChatResponse {
    private String id;
    private String tenKhachHang;
    private String anhKhachHang;
    private Long lanCuoiHoatDong;
    private long soTinNhanChuaDoc;
}
