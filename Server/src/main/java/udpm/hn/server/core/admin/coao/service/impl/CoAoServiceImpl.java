package udpm.hn.server.core.admin.coao.service.impl;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.coao.dto.request.AddCoAoRequest;
import udpm.hn.server.core.admin.coao.dto.request.SearchCoAoRequest;
import udpm.hn.server.core.admin.coao.repository.ADCoAoRepository;
import udpm.hn.server.core.admin.coao.service.CoAoService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.CoAo;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CoAoServiceImpl implements CoAoService {

  ADCoAoRepository coAoRepository;

  @Override
  public ResponseObject<?> getAllCoAo(SearchCoAoRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(coAoRepository.getAllCoAo(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách cổ áo thành công");
  }

  @Override
  public ResponseObject<?> getDetailCoAo(String id) {
    return coAoRepository
        .getDetailById(id)
        .map(data -> new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết cổ áo thành công"))
        .orElseGet(() -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Cổ áo không tồn tại"));
  }

  @Override
  public ResponseObject<?> addCoAo(AddCoAoRequest request) {
    String tenCoAo = ProductValidationUtils.normalizeName(request.getTenCoAo());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenCoAo, "Tên cổ áo", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    if (coAoRepository.existsByTenCoAoIgnoreCase(tenCoAo)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên cổ áo đã tồn tại");
    }
    CoAo coAo = new CoAo();
    coAo.setMaCoAo(generateMaCoAo());
    coAo.setTenCoAo(tenCoAo);
    coAoRepository.save(coAo);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo cổ áo thành công");
  }

  @Override
  public ResponseObject<?> updateCoAo(String id, AddCoAoRequest request) {
    Optional<CoAo> coAoOptional = coAoRepository.findById(id);
    if (coAoOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Cổ áo không tồn tại");
    }
    String tenCoAo = ProductValidationUtils.normalizeName(request.getTenCoAo());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenCoAo, "Tên cổ áo", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    CoAo coAo = coAoOptional.get();
    if (coAoRepository.existsByTenCoAoIgnoreCaseAndIdNot(tenCoAo, coAo.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên cổ áo đã tồn tại");
    }
    coAo.setTenCoAo(tenCoAo);
    coAoRepository.save(coAo);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật cổ áo thành công");
  }

  @Override
  public ResponseObject<?> changeStatusCoAo(String id) {
    Optional<CoAo> coAoOptional = coAoRepository.findById(id);
    if (coAoOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Cổ áo không tồn tại");
    }
    CoAo coAo = coAoOptional.get();
    coAo.setTrangThai(
        EntityStatus.ACTIVE.equals(coAo.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE);
    coAoRepository.save(coAo);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái cổ áo thành công");
  }

  private String generateMaCoAo() {
    int sequence = Optional.ofNullable(coAoRepository.getNextMaCoAoSequence()).orElse(1);
    String maCoAo = "COA" + sequence;
    while (coAoRepository.existsByMaCoAo(maCoAo)) {
      sequence++;
      maCoAo = "COA" + sequence;
    }
    return maCoAo;
  }
}
