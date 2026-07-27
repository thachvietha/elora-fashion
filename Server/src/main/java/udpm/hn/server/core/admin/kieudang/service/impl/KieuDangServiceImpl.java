package udpm.hn.server.core.admin.kieudang.service.impl;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.kieudang.dto.request.AddKieuDangRequest;
import udpm.hn.server.core.admin.kieudang.dto.request.SearchKieuDangRequest;
import udpm.hn.server.core.admin.kieudang.repository.ADKieuDangRepository;
import udpm.hn.server.core.admin.kieudang.service.KieuDangService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.KieuDang;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KieuDangServiceImpl implements KieuDangService {

    ADKieuDangRepository kieuDangRepository;

    @Override
    public ResponseObject<?> getAllKieuDang(SearchKieuDangRequest request) {
        if (request.getPage() <= 0) {
            request.setPage(1);
        }
        Pageable pageable = Helper.createPageable(request, "ngay_tao");
        return new ResponseObject<>(
            PageableObject.of(kieuDangRepository.getAllKieuDang(request, pageable)),
            HttpStatus.OK,
            "Lấy danh sách kiểu dáng thành công");
    }

    @Override
    public ResponseObject<?> getDetailKieuDang(String id) {
        return kieuDangRepository
            .getDetailById(id)
            .map(data -> new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết kiểu dáng thành công"))
            .orElseGet(() -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Kiểu dáng không tồn tại"));
    }

    @Override
    public ResponseObject<?> addKieuDang(AddKieuDangRequest request) {
        String tenKieuDang = ProductValidationUtils.normalizeName(request.getTenKieuDang());
        Optional<String> validationError =
            ProductValidationUtils.validateName(tenKieuDang, "Tên kiểu dáng", 2, 100, false);
        if (validationError.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
        }
        if (kieuDangRepository.existsByTenKieuDangIgnoreCase(tenKieuDang)) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên kiểu dáng đã tồn tại");
        }
        KieuDang kieuDang = new KieuDang();
        kieuDang.setMaKieuDang(generateMaKieuDang());
        kieuDang.setTenKieuDang(tenKieuDang);
        kieuDangRepository.save(kieuDang);
        return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo kiểu dáng thành công");
    }

    @Override
    public ResponseObject<?> updateKieuDang(String id, AddKieuDangRequest request) {
        Optional<KieuDang> kieuDangOptional = kieuDangRepository.findById(id);
        if (kieuDangOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Kiểu dáng không tồn tại");
        }
        String tenKieuDang = ProductValidationUtils.normalizeName(request.getTenKieuDang());
        Optional<String> validationError =
            ProductValidationUtils.validateName(tenKieuDang, "Tên kiểu dáng", 2, 100, false);
        if (validationError.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
        }
        KieuDang kieuDang = kieuDangOptional.get();
        if (kieuDangRepository.existsByTenKieuDangIgnoreCaseAndIdNot(tenKieuDang, kieuDang.getId())) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên kiểu dáng đã tồn tại");
        }
        kieuDang.setTenKieuDang(tenKieuDang);
        kieuDangRepository.save(kieuDang);
        return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật kiểu dáng thành công");
    }

    @Override
    public ResponseObject<?> changeStatusKieuDang(String id) {
        Optional<KieuDang> kieuDangOptional = kieuDangRepository.findById(id);
        if (kieuDangOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Kiểu dáng không tồn tại");
        }
        KieuDang kieuDang = kieuDangOptional.get();
        kieuDang.setTrangThai(
            EntityStatus.ACTIVE.equals(kieuDang.getTrangThai())
                ? EntityStatus.INACTIVE
                : EntityStatus.ACTIVE);
        kieuDangRepository.save(kieuDang);
        return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái kiểu dáng thành công");
    }

    private String generateMaKieuDang() {
        int sequence = Optional.ofNullable(kieuDangRepository.getNextMaKieuDangSequence()).orElse(1);
        String maKieuDang = "KD" + sequence;
        while (kieuDangRepository.existsByMaKieuDang(maKieuDang)) {
            sequence++;
            maKieuDang = "KD" + sequence;
        }
        return maKieuDang;
    }
}
