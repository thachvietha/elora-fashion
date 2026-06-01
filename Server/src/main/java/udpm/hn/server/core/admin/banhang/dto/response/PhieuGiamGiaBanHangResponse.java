package udpm.hn.server.core.admin.banhang.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhieuGiamGiaBanHangResponse {
    PhieuGiamGiaThichHopResponse phieuGiamGiaThichHopResponse;
    List<PhieuGiamGiaGoiYResponse> phieuGiamGiaGoiYResponseList;
}
