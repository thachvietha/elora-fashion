package udpm.hn.server.core.admin.thongke.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TrangThaiDonDTO {
    private String trangThai;
    private long count;
    private int pct;
}