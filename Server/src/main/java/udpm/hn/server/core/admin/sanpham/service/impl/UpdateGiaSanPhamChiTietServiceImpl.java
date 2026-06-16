package udpm.hn.server.core.admin.sanpham.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.sanpham.service.SanPhamService;
import udpm.hn.server.core.admin.sanpham.service.UpdateGiaSanPhamChiTietService;
import udpm.hn.server.entity.ChiTietDotGiamGia;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;
import udpm.hn.server.repository.ChiTietDotGiamGiaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class UpdateGiaSanPhamChiTietServiceImpl implements UpdateGiaSanPhamChiTietService {


    ChiTietDotGiamGiaRepository chiTietDotGiamGiaRepository;


    @Override
    public void updateGiaThuocDotGiamGia(BigDecimal gia, SanPhamChiTiet chiTiet) {

        Optional<ChiTietDotGiamGia>chiTietDotGiamGiaOptional=chiTietDotGiamGiaRepository.findByDotGiamGia_TrangThaiDotGiamGiaAndSanPhamChiTiet(EntityTrangThaiDotGiamGia.ONGOING,chiTiet);
        if(chiTietDotGiamGiaOptional.isPresent()){
            ChiTietDotGiamGia chiTietDotGiamGia=chiTietDotGiamGiaOptional.get();
            BigDecimal giaSauGiam = gia
                    .multiply(BigDecimal.valueOf(100).subtract(chiTietDotGiamGia.getDotGiamGia().getGiaTriGiamGia()))
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
            chiTietDotGiamGia.setGiaTrcGiamGia(gia);
            chiTietDotGiamGia.setGiaSauGiam(giaSauGiam);
            chiTietDotGiamGiaRepository.save(chiTietDotGiamGia);
        }


    }
}
