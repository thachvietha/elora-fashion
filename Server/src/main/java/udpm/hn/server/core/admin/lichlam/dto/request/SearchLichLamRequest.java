package udpm.hn.server.core.admin.lichlam.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class SearchLichLamRequest extends PageableRequest {


    private String tuNgay;   // format: YYYY-MM-DD

    private String denNgay;  // format: YYYY-MM-DD

    private String caLamId;

    private String maOrTenNhanVien;

}