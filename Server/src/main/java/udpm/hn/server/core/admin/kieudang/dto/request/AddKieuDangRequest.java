package udpm.hn.server.core.admin.kieudang.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddKieuDangRequest {
    @NotBlank(message = "Tên kiểu dáng không được để trống")
    private String tenKieuDang;
}
