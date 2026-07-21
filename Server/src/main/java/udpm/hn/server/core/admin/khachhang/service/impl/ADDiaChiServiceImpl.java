package udpm.hn.server.core.admin.khachhang.service.impl;

import java.util.List;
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

    // Giá trị mặc định thực sự sẽ dùng để lưu (có thể bị ép bên dưới)
    boolean diaChiMacDinh = Boolean.TRUE.equals(request.getDiaChiMacDinh());

    if (idKhachHang == null) {
      if (adDiaChiRepository.existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndIdNot(
              diaChiChiTiet, request.getMaPhuongXa(), request.getMaTinhThanh(), diaChi.getId())) {
        return new ResponseObject<>(null, HttpStatus.CONFLICT, "Địa chỉ này đã tồn tại ");
      }

      // Địa chỉ CHƯA gắn với bất kỳ khách hàng nào thì khái niệm "mặc định" chưa có ý nghĩa
      // (vì mặc định luôn là mặc định của MỘT khách hàng cụ thể). Ép về false bất kể FE gửi gì
      // lên, tránh trường hợp nhiều địa chỉ "mồ côi" cùng được đánh dấu mặc định, hoặc
      // resetDiaChiMacDinh(null) làm reset chéo mặc định của các phiên tạo khách hàng khác đang
      // chạy song song. Việc chốt "địa chỉ nào là mặc định" sẽ diễn ra duy nhất ở bước gắn địa chỉ
      // vào khách hàng (addKhachHang / updateKhachHang trong ADKhachHangServiceImpl).
      diaChiMacDinh = false;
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

      // Nếu đây là địa chỉ ĐẦU TIÊN của khách hàng thì luôn phải là mặc định,
      // bất kể FE gửi giá trị gì lên (đồng bộ với luồng importKhachHang).
      List<DiaChi> existingAddresses = adDiaChiRepository.findByKhachHang_Id(idKhachHang);
      if (existingAddresses == null || existingAddresses.isEmpty()) {
        diaChiMacDinh = true;
      }
    }

    diaChi.setTinhThanh(request.getTinhThanh());
    diaChi.setMaTinhThanh(request.getMaTinhThanh());
    diaChi.setPhuongXa(request.getPhuongXa());
    diaChi.setMaPhuongXa(request.getMaPhuongXa());
    diaChi.setDiaChiChiTiet(diaChiChiTiet);

    // resetDiaChiMacDinh chỉ còn được gọi khi idKhachHang != null (đã gắn khách hàng thật),
    // tránh trường hợp id null gây reset chéo mặc định của các khách hàng/phiên khác.
    if (diaChiMacDinh && idKhachHang != null) {
      adDiaChiRepository.resetDiaChiMacDinh(idKhachHang);
    }
    diaChi.setDiaChiMacDinh(diaChiMacDinh);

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

    // So sánh an toàn (null-safe): coi null là "chưa phải mặc định"
    boolean currentMacDinh = Boolean.TRUE.equals(diaChi.getDiaChiMacDinh());
    boolean requestMacDinh = Boolean.TRUE.equals(request.getDiaChiMacDinh());

    if (requestMacDinh && !currentMacDinh) {
      // Chuyển địa chỉ này thành mặc định -> reset các địa chỉ mặc định cũ của KH
      if (idKhachHang != null) {
        adDiaChiRepository.resetDiaChiMacDinh(idKhachHang);
      }
      diaChi.setDiaChiMacDinh(true);
    } else if (requestMacDinh == currentMacDinh) {
      // Giữ nguyên trạng thái mặc định (true giữ true, false giữ false)
      diaChi.setDiaChiMacDinh(requestMacDinh);
    } else {
      // currentMacDinh = true, requestMacDinh = false:
      // không cho phép bỏ mặc định trực tiếp mà không chỉ định địa chỉ khác làm mặc định thay thế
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

    if (diaChi.getTrangThai() != null && diaChi.getTrangThai().equals(EntityStatus.INACTIVE)) {
      return new ResponseObject<>(
              null, HttpStatus.CONFLICT, "Không thể đặt mặc định cho địa chỉ đang ngưng hoạt động");
    }

    // Bỏ mặc định tất cả địa chỉ của khách hàng này
    adDiaChiRepository.resetDiaChiMacDinh(idKhachHang);

    // Set mặc định cho địa chỉ được chọn
    diaChi.setDiaChiMacDinh(true);
    adDiaChiRepository.save(diaChi);

    return new ResponseObject<>(null, HttpStatus.OK, "Đặt địa chỉ mặc định thành công");
  }
}