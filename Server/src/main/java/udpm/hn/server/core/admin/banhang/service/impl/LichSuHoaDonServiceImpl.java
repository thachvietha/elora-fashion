package udpm.hn.server.core.admin.banhang.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.service.LichSuHoaDonService;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichSuHoaDon;
import udpm.hn.server.repository.LichSuHoaDonRepository;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class LichSuHoaDonServiceImpl implements LichSuHoaDonService {
    LichSuHoaDonRepository lichSuHoaDonRepository;
    @Override
    public void luuLichSuHoaDon(HoaDon hoaDon, String hanhDong, String ghiChu) {
        LichSuHoaDon lichSu = new LichSuHoaDon();
        lichSu.setHoaDon(hoaDon);
        lichSu.setHanhDong(hanhDong);
        lichSu.setGhiChu(ghiChu);
        lichSuHoaDonRepository.save(lichSu);
    }
}
