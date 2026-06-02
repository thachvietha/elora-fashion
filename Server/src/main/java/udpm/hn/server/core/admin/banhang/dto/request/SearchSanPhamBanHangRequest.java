package udpm.hn.server.core.admin.banhang.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.core.common.base.PageableRequest;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SearchSanPhamBanHangRequest extends PageableRequest {
    String tenOrMa;
     String mauSacId;
     String kichCoId;
     BigDecimal donGiaFrom;
     BigDecimal donGiaTo;
}
