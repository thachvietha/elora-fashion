package udpm.hn.server.core.admin.calam.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AddAndUpdateCaLamRequest {
    private String tenCaLam;
    private LocalTime thoiGianBatDau;
    private LocalTime thoiGianKetThuc;
    private String maMau;
}
