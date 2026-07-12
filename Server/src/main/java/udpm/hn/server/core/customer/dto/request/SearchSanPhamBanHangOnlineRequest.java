package udpm.hn.server.core.customer.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import udpm.hn.server.core.common.base.PageableRequest;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchSanPhamBanHangOnlineRequest extends PageableRequest {
  String tenOrMa;
}
