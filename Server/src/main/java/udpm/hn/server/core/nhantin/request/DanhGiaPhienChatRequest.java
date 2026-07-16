package udpm.hn.server.core.nhantin.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DanhGiaPhienChatRequest {

    @NotBlank(message = "Phiên chat ID không được để trống")
    private String phienChatId;

    @NotNull(message = "Điểm đánh giá không được để trống")
    @Min(value = 1, message = "Điểm đánh giá tối thiểu là 1")
    @Max(value = 5, message = "Điểm đánh giá tối đa là 5")
    private Integer diemDanhGia;

    @Size(max = 500, message = "Nhận xét không được vượt quá 500 ký tự")
    private String nhanXet;
}
