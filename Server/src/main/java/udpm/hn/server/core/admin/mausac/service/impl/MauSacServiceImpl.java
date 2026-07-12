package udpm.hn.server.core.admin.mausac.service.impl;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.mausac.dto.request.AddMauSacRequest;
import udpm.hn.server.core.admin.mausac.dto.request.SearchMauSacRequest;
import udpm.hn.server.core.admin.mausac.repository.ADMauSacRepository;
import udpm.hn.server.core.admin.mausac.service.MauSacService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.MauSac;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MauSacServiceImpl implements MauSacService {

  ADMauSacRepository mauSacRepository;

  @Override
  public ResponseObject<?> getAllMauSac(SearchMauSacRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(mauSacRepository.getAllMauSac(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách màu sắc thành công");
  }

  @Override
  public ResponseObject<?> getDetailMauSac(String id) {
    return mauSacRepository
        .getDetailById(id)
        .map(data -> new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết màu sắc thành công"))
        .orElseGet(() -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Màu sắc không tồn tại"));
  }

  @Override
  public ResponseObject<?> addMauSac(AddMauSacRequest request) {
    String tenMauSac = ProductValidationUtils.normalizeName(request.getTenMauSac());
    String maMauHex = ProductValidationUtils.normalizeHex(request.getMaMauHex());
    ResponseObject<?> validation = validateRequest(tenMauSac, maMauHex);
    if (!validation.isSuccess()) {
      return validation;
    }
    if (mauSacRepository.existsByTenMauSacIgnoreCase(tenMauSac)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên màu sắc đã tồn tại");
    }
    if (mauSacRepository.existsByMaMauHexIgnoreCase(maMauHex)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Mã màu hex đã được sử dụng");
    }

    MauSac mauSac = new MauSac();
    mauSac.setMaMauSac(generateMaMauSac());
    mauSac.setTenMauSac(tenMauSac);
    mauSac.setMaMauHex(maMauHex);
    mauSacRepository.save(mauSac);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo màu sắc thành công");
  }

  @Override
  public ResponseObject<?> updateMauSac(String id, AddMauSacRequest request) {
    Optional<MauSac> mauSacOptional = mauSacRepository.findById(id);
    if (mauSacOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Màu sắc không tồn tại");
    }

    String tenMauSac = ProductValidationUtils.normalizeName(request.getTenMauSac());
    String maMauHex = ProductValidationUtils.normalizeHex(request.getMaMauHex());
    ResponseObject<?> validation = validateRequest(tenMauSac, maMauHex);
    if (!validation.isSuccess()) {
      return validation;
    }

    MauSac mauSac = mauSacOptional.get();
    if (mauSacRepository.existsByTenMauSacIgnoreCaseAndIdNot(tenMauSac, mauSac.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên màu sắc đã tồn tại");
    }
    if (mauSacRepository.existsByMaMauHexIgnoreCaseAndIdNot(maMauHex, mauSac.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Mã màu hex đã được sử dụng");
    }

    mauSac.setTenMauSac(tenMauSac);
    mauSac.setMaMauHex(maMauHex);
    mauSacRepository.save(mauSac);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật màu sắc thành công");
  }

  @Override
  public ResponseObject<?> changeStatusMauSac(String id) {
    Optional<MauSac> mauSacOptional = mauSacRepository.findById(id);
    if (mauSacOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Màu sắc không tồn tại");
    }
    MauSac mauSac = mauSacOptional.get();
    mauSac.setTrangThai(
        EntityStatus.ACTIVE.equals(mauSac.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE);
    mauSacRepository.save(mauSac);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái màu sắc thành công");
  }

  private ResponseObject<?> validateRequest(String tenMauSac, String maMauHex) {
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenMauSac, "Tên màu sắc", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    if (!ProductValidationUtils.isValidHex(maMauHex)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Mã màu hex không hợp lệ");
    }
    return ResponseObject.successForward(null, "Hợp lệ");
  }

  private String generateMaMauSac() {
    int sequence = Optional.ofNullable(mauSacRepository.getNextMaMauSacSequence()).orElse(1);
    String maMauSac = "MS" + sequence;
    while (mauSacRepository.existsByMaMauSac(maMauSac)) {
      sequence++;
      maMauSac = "MS" + sequence;
    }
    return maMauSac;
  }
}
