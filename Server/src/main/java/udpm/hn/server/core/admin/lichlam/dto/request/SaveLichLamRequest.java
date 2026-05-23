package udpm.hn.server.core.admin.lichlam.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SaveLichLamRequest {
    private String ngayLamViec; // yyyy-MM-dd
    private String caLamId;
    private List<String> nhanVienIds;
    private String moTa;
}
