package udpm.hn.server.core.admin.tayao.service.impl;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.tayao.dto.request.AddTayAoRequest;
import udpm.hn.server.core.admin.tayao.dto.request.SearchTayAoRequest;
import udpm.hn.server.core.admin.tayao.repository.ADTayAoRepository;
import udpm.hn.server.core.admin.tayao.service.TayAoService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.OngTayAo;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TayAoServiceImpl implements TayAoService {

  ADTayAoRepository tayAoRepository;

  @Override
  public ResponseObject<?> getAllTayAo(SearchTayAoRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(tayAoRepository.getAllTayAo(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách tay áo thành công");
  }

  @Override
  public ResponseObject<?> getDetailTayAo(String id) {
    return tayAoRepository
        .getDetailById(id)
        .map(data -> new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết tay áo thành công"))
        .orElseGet(() -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Tay áo không tồn tại"));
  }

  @Override
  public ResponseObject<?> addTayAo(AddTayAoRequest request) {
    String tenTayAo = ProductValidationUtils.normalizeName(request.getTenTayAo());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenTayAo, "Tên tay áo", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    if (tayAoRepository.existsByTenTayAoIgnoreCase(tenTayAo)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên tay áo đã tồn tại");
    }
    OngTayAo tayAo = new OngTayAo();
    tayAo.setMaTayAo(generateMaTayAo());
    tayAo.setTenTayAo(tenTayAo);
    tayAoRepository.save(tayAo);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo tay áo thành công");
  }

  @Override
  public ResponseObject<?> updateTayAo(String id, AddTayAoRequest request) {
    Optional<OngTayAo> tayAoOptional = tayAoRepository.findById(id);
    if (tayAoOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Tay áo không tồn tại");
    }
    String tenTayAo = ProductValidationUtils.normalizeName(request.getTenTayAo());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenTayAo, "Tên tay áo", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    OngTayAo tayAo = tayAoOptional.get();
    if (tayAoRepository.existsByTenTayAoIgnoreCaseAndIdNot(tenTayAo, tayAo.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên tay áo đã tồn tại");
    }
    tayAo.setTenTayAo(tenTayAo);
    tayAoRepository.save(tayAo);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật tay áo thành công");
  }

  @Override
  public ResponseObject<?> changeStatusTayAo(String id) {
    Optional<OngTayAo> tayAoOptional = tayAoRepository.findById(id);
    if (tayAoOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Tay áo không tồn tại");
    }
    OngTayAo tayAo = tayAoOptional.get();
    tayAo.setTrangThai(
        EntityStatus.ACTIVE.equals(tayAo.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE);
    tayAoRepository.save(tayAo);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái tay áo thành công");
  }

  private String generateMaTayAo() {
    int sequence = Optional.ofNullable(tayAoRepository.getNextMaTayAoSequence()).orElse(1);
    String maTayAo = "TA" + sequence;
    while (tayAoRepository.existsByMaTayAo(maTayAo)) {
      sequence++;
      maTayAo = "TA" + sequence;
    }
    return maTayAo;
  }
}
