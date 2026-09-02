package udpm.hn.server.core.customer.service.impl;

import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerDiaChiRequest;
import udpm.hn.server.core.customer.service.CustomerDiaChiService;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.repository.DiaChiRepository;
import udpm.hn.server.repository.KhachHangRepository;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerDiaChiServiceImpl implements CustomerDiaChiService {

  DiaChiRepository diaChiRepository;
  KhachHangRepository khachHangRepository;

  @Override
  public ResponseObject<List<DiaChi>> getAllDiaChi(String customerId) {
    customerId = resolveCustomerId(customerId);
    List<DiaChi> list =
        diaChiRepository.findByKhachHang_IdOrderByDiaChiMacDinhDescNgayTaoDesc(customerId);
    return new ResponseObject<>(list, HttpStatus.OK, "Lấy danh sách địa chỉ thành công");
  }

  @Override
  @Transactional
  public ResponseObject<DiaChi> createDiaChi(String customerId, CustomerDiaChiRequest request) {
    customerId = resolveCustomerId(customerId);
    KhachHang khachHang =
        khachHangRepository
            .findById(customerId)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));

    List<DiaChi> existingList =
        diaChiRepository.findByKhachHang_IdOrderByDiaChiMacDinhDescNgayTaoDesc(customerId);
    boolean isFirst = existingList.isEmpty();

    boolean isDefault =
        isFirst || (request.getDiaChiMacDinh() != null && request.getDiaChiMacDinh());

    if (isDefault) {
      diaChiRepository.resetDiaChiMacDinhByKhachHangId(customerId);
    }

    DiaChi diaChi = new DiaChi();
    diaChi.setKhachHang(khachHang);
    diaChi.setMaTinhThanh(request.getMaTinhThanh());
    diaChi.setTinhThanh(request.getTinhThanh());
    diaChi.setMaPhuongXa(request.getMaPhuongXa());
    diaChi.setPhuongXa(request.getPhuongXa());
    diaChi.setDiaChiChiTiet(request.getDiaChiChiTiet());
    diaChi.setDiaChiMacDinh(isDefault);
    diaChi.setTrangThai(EntityStatus.ACTIVE);

    DiaChi saved = diaChiRepository.save(diaChi);
    return new ResponseObject<>(saved, HttpStatus.CREATED, "Lưu địa chỉ thành công");
  }

  @Override
  @Transactional
  public ResponseObject<DiaChi> updateDiaChi(
      String customerId, String diaChiId, CustomerDiaChiRequest request) {
    customerId = resolveCustomerId(customerId);
    DiaChi diaChi =
        diaChiRepository
            .findById(diaChiId)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy địa chỉ"));

    if (diaChi.getKhachHang() == null || !diaChi.getKhachHang().getId().equals(customerId)) {
      throw new AppException(HttpStatus.FORBIDDEN, "Bạn không có quyền thao tác trên địa chỉ này");
    }

    boolean setDefault = Boolean.TRUE.equals(request.getDiaChiMacDinh());
    if (setDefault) {
      diaChiRepository.resetDiaChiMacDinhByKhachHangId(customerId);
    }

    diaChi.setMaTinhThanh(request.getMaTinhThanh());
    diaChi.setTinhThanh(request.getTinhThanh());
    diaChi.setMaPhuongXa(request.getMaPhuongXa());
    diaChi.setPhuongXa(request.getPhuongXa());
    diaChi.setDiaChiChiTiet(request.getDiaChiChiTiet());
    diaChi.setDiaChiMacDinh(setDefault || Boolean.TRUE.equals(diaChi.getDiaChiMacDinh()));

    DiaChi saved = diaChiRepository.save(diaChi);
    return new ResponseObject<>(saved, HttpStatus.OK, "Cập nhật địa chỉ thành công");
  }

  @Override
  @Transactional
  public ResponseObject<Void> setDiaChiMacDinh(String customerId, String diaChiId) {
    customerId = resolveCustomerId(customerId);
    DiaChi diaChi =
        diaChiRepository
            .findById(diaChiId)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy địa chỉ"));

    if (diaChi.getKhachHang() == null || !diaChi.getKhachHang().getId().equals(customerId)) {
      throw new AppException(HttpStatus.FORBIDDEN, "Bạn không có quyền thao tác trên địa chỉ này");
    }

    diaChiRepository.resetDiaChiMacDinhByKhachHangId(customerId);
    diaChi.setDiaChiMacDinh(true);
    diaChiRepository.save(diaChi);

    return new ResponseObject<>(null, HttpStatus.OK, "Đặt địa chỉ mặc định thành công");
  }

  @Override
  @Transactional
  public ResponseObject<Void> deleteDiaChi(String customerId, String diaChiId) {
    customerId = resolveCustomerId(customerId);
    DiaChi diaChi =
        diaChiRepository
            .findById(diaChiId)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy địa chỉ"));

    if (diaChi.getKhachHang() == null || !diaChi.getKhachHang().getId().equals(customerId)) {
      throw new AppException(HttpStatus.FORBIDDEN, "Bạn không có quyền thao tác trên địa chỉ này");
    }

    boolean wasDefault = diaChi.getDiaChiMacDinh() != null && diaChi.getDiaChiMacDinh();
    diaChiRepository.delete(diaChi);

    if (wasDefault) {
      // Set first remaining address as default
      List<DiaChi> remaining =
          diaChiRepository.findByKhachHang_IdOrderByDiaChiMacDinhDescNgayTaoDesc(customerId);
      if (!remaining.isEmpty()) {
        DiaChi newDefault = remaining.get(0);
        newDefault.setDiaChiMacDinh(true);
        diaChiRepository.save(newDefault);
      }
    }

    return new ResponseObject<>(null, HttpStatus.OK, "Xóa địa chỉ thành công");
  }

  private String resolveCustomerId(String customerIdentifier) {
    return khachHangRepository
        .findById(customerIdentifier)
        .or(() -> khachHangRepository.findByEmail(customerIdentifier))
        .map(KhachHang::getId)
        .orElseThrow(
            () -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));
  }
}
