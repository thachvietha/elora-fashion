package udpm.hn.server.core.admin.thongke.dto;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoanhThuDTO {
    private List<String> labels;
    private List<Long> values;
}