package udpm.hn.server.core.admin.thongke.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SizeDistributionDTO {
    private List<String> kichCo;
    private List<Long> soLuong;
}