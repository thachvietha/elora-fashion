package udpm.hn.server.core.nhantin.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MarkAsReadRequest {
    private String phienChatId;
    private String nguoiDocId; // ID của người đọc (nhân viên hoặc khách hàng)
}
