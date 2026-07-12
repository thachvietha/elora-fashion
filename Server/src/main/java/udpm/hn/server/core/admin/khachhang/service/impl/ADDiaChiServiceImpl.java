package udpm.hn.server.core.admin.khachhang.service.impl;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.khachhang.dto.request.ADAddAndUpdateDiaChiKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchDiaChiKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.repository.ADDiaChiRepository;
import udpm.hn.server.core.admin.khachhang.repository.ADKhachHangRepository;
import udpm.hn.server.core.admin.khachhang.service.ADDiaChiService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;

@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ADDiaChiServiceImpl implements ADDiaChiService {
  ADDiaChiRepository adDiaChiRepository;
  ADKhachHangRepository adKhachHangRepository;

  @Override
  public ResponseObject<?> getAllDiaChiKhachHang(ADSearchDiaChiKhachHangRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(adDiaChiRepository.getAllDiaChiKhachHang(pageable, request)),
        HttpStatus.OK,
        "Lấy thành công khách hàng thành công");
  }

  @Transactional
  @Override
  public ResponseObject<?> addDiaChiKhachHang(ADAddAndUpdateDiaChiKhachHangRequest request) {
    DiaChi diaChi = new DiaChi();
    String diaChiChiTiet = Helper.normalizeSpace(request.getDiaChiChiTiet());
    String idKhachHang = request.getKhachHangId() != null ? request.getKhachHangId() : null;
    if (idKhachHang == null) {
      if (adDiaChiRepository.existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndIdNot(
          diaChiChiTiet, request.getMaPhuongXa(), request.getMaTinhThanh(), diaChi.getId())) {
        return new ResponseObject<>(null, HttpStatus.CONFLICT, "Địa chỉ này đã tồn tại ");
      }
    } else {

      if (adDiaChiRepository
          .existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndKhachHangIdAndIdNot(
              diaChiChiTiet,
              request.getMaPhuongXa(),
              request.getMaTinhThanh(),
              idKhachHang,
              diaChi.getId())) {
        return new ResponseObject<>(null, HttpStatus.CONFLICT, "Địa chỉ này đã tồn tại ");
      }
      Optional<KhachHang> khachHangOptional =
          adKhachHangRepository.findById(request.getKhachHangId());
      if (khachHangOptional.isPresent()) {
        KhachHang khachHang = khachHangOptional.get();
        diaChi.setKhachHang(khachHang);
      }
    }

    diaChi.setTinhThanh(request.getTinhThanh());
    diaChi.setMaTinhThanh(request.getMaTinhThanh());
    diaChi.setPhuongXa(request.getPhuongXa());
    diaChi.setMaPhuongXa(request.getMaPhuongXa());
    diaChi.setDiaChiChiTiet(diaChiChiTiet);
    if (Boolean.TRUE.equals(request.getDiaChiMacDinh())) {
      adDiaChiRepository.resetDiaChiMacDinh(idKhachHang);
    }
    diaChi.setDiaChiMacDinh(request.getDiaChiMacDinh());
    DiaChi savedDiaChi = adDiaChiRepository.save(diaChi);
    return new ResponseObject<>(savedDiaChi.getId(), HttpStatus.CREATED, "Tạo địa chỉ thành công");
  }

  @Override
  public ResponseObject<?> changeStatusDiaChiKhachHang(String id) {
    Optional<DiaChi> diaChiOptional = adDiaChiRepository.findById(id);
    if (diaChiOptional.isPresent()) {
      DiaChi diaChi = diaChiOptional.get();
      if (diaChi.getTrangThai().equals(EntityStatus.ACTIVE)) {
        diaChi.setTrangThai(EntityStatus.INACTIVE);
      } else diaChi.setTrangThai(EntityStatus.ACTIVE);
      adDiaChiRepository.save(diaChi);
      return new ResponseObject<>(null, HttpStatus.OK, "Thay đổi trạng thái địa chỉ thành công");

    } else return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy địa chỉ");
  }

  @Transactional
  @Override
  public ResponseObject<?> updateDiaChiKhachHang(
      ADAddAndUpdateDiaChiKhachHangRequest request, String id) {
    Optional<DiaChi> diaChiOptional = adDiaChiRepository.findById(id);
    if (!diaChiOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Không tìm thấy địa chỉ");
    }
    DiaChi diaChi = diaChiOptional.get();
    String diaChiChiTiet = Helper.normalizeSpace(request.getDiaChiChiTiet());
    String idKhachHang = diaChi.getKhachHang() != null ? diaChi.getKhachHang().getId() : null;
    if (idKhachHang == null) {
      if (adDiaChiRepository.existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndIdNot(
          diaChiChiTiet, request.getMaPhuongXa(), request.getMaTinhThanh(), diaChi.getId())) {
        return new ResponseObject<>(null, HttpStatus.CONFLICT, "Địa chỉ này đã tồn tại");
      }
    } else {
      if (adDiaChiRepository
          .existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndKhachHangIdAndIdNot(
              diaChiChiTiet,
              request.getMaPhuongXa(),
              request.getMaTinhThanh(),
              idKhachHang,
              diaChi.getId())) {
        return new ResponseObject<>(null, HttpStatus.CONFLICT, "Địa chỉ này đã tồn tại");
      }
    }
    diaChi.setTinhThanh(request.getTinhThanh());
    diaChi.setMaTinhThanh(request.getMaTinhThanh());
    diaChi.setPhuongXa(request.getPhuongXa());
    diaChi.setMaPhuongXa(request.getMaPhuongXa());
    diaChi.setDiaChiChiTiet(diaChiChiTiet);

    if (Boolean.TRUE.equals(request.getDiaChiMacDinh()) && !diaChi.getDiaChiMacDinh()) {

      adDiaChiRepository.resetDiaChiMacDinh(idKhachHang);
      diaChi.setDiaChiMacDinh(request.getDiaChiMacDinh());
    } else if (diaChi.getDiaChiMacDinh().equals(request.getDiaChiMacDinh())) {
      diaChi.setDiaChiMacDinh(request.getDiaChiMacDinh());
    } else {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Phải có 1 địa chỉ mặc định");
    }

    adDiaChiRepository.save(diaChi);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật địa chỉ thành công");
  }

  @Transactional
  @Override
  public ResponseObject<?> setDiaChiMacDinh(String id) {
    Optional<DiaChi> diaChiOptional = adDiaChiRepository.findById(id);
    if (diaChiOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy địa chỉ");
    }

    DiaChi diaChi = diaChiOptional.get();
    String idKhachHang = diaChi.getKhachHang() != null ? diaChi.getKhachHang().getId() : null;

    if (idKhachHang == null) {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Địa chỉ không thuộc khách hàng nào");
    }

    // Bỏ mặc định tất cả địa chỉ của khách hàng này
    adDiaChiRepository.resetDiaChiMacDinh(idKhachHang);

    // Set mặc định cho địa chỉ được chọn
    diaChi.setDiaChiMacDinh(true);
    adDiaChiRepository.save(diaChi);

    return new ResponseObject<>(null, HttpStatus.OK, "Đặt địa chỉ mặc định thành công");
  }
}
