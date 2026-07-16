package udpm.hn.server.core.customer.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class TraCuuDonHangRequest extends PageableRequest {
  private String searchTerm;
}
