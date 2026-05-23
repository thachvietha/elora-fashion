package udpm.hn.server.core.nhantin.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SendMessageRequest {
    private String phienChatId;
    private String nguoiGuiId; // Có thể là khách hàng hoặc nhân viên
    private String noiDung;
    private List<String> anhUrls; // Danh sách URL ảnh (đã upload Cloudinary)
}
