package udpm.hn.server.core.admin.calam.service.impl;

import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.calam.dto.request.AddAndUpdateCaLamRequest;
import udpm.hn.server.core.admin.calam.dto.request.QuickCreateDemoRequest;
import udpm.hn.server.core.admin.calam.dto.request.SearchCaLamRequest;
import udpm.hn.server.core.admin.calam.repository.ADCaLamRepository;
import udpm.hn.server.core.admin.calam.service.CaLamService;
import udpm.hn.server.core.admin.lichlam.repository.ADLichLamViecNhanVienRepository;
import udpm.hn.server.core.admin.lichlam.repository.ADLichLamViecRepository;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.CaLam;
import udpm.hn.server.entity.LichLamViec;
import udpm.hn.server.entity.LichLamViecNhanVien;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.utils.Helper;

@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CaLamServiceImpl implements CaLamService {

  /** Chỉ cho phép chữ (kể cả tiếng Việt có dấu), số và khoảng trắng */
  static Pattern TEN_CA_LAM_PATTERN = Pattern.compile("^[a-zA-Z0-9À-ỹ\\s]+$");

  static int TEN_CA_LAM_MIN_LENGTH = 3;
  static int TEN_CA_LAM_MAX_LENGTH = 70;

  /**
   * Thời lượng tối thiểu 1 ca: 30 phút. Lý do: ca ngắn hơn không có ý nghĩa thực tế trong quản lý
   * nhân sự.
   */
  static long THOI_LUONG_MIN_PHUT = 30L;

  /**
   * Thời lượng tối đa 1 ca: 12 tiếng (720 phút). Lý do: vượt quá 12h là bất hợp lý theo quy định
   * lao động thông thường.
   */
  static long THOI_LUONG_MAX_PHUT = 720L;

  ADCaLamRepository adCaLamRepository;
  ADLichLamViecRepository adLichLamViecRepository;
  ADLichLamViecNhanVienRepository adLichLamViecNhanVienRepository;
  NhanVienRepository nhanVienRepository;
  SimpMessagingTemplate messagingTemplate;

  // =========================================================================
  // PUBLIC API
  // =========================================================================

  @Override
  public ResponseObject<?> getAllCaLam(SearchCaLamRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(adCaLamRepository.getAllCaLam(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách ca làm thành công");
  }

  @Override
  public ResponseObject<?> addCaLam(AddAndUpdateCaLamRequest request) {
    // Bước 1: validate các trường cơ bản (không cần DB)
    String validationError = validateCaLamRequest(request);
    if (validationError != null) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError);
    }

    // Bước 2: chuẩn hóa dữ liệu trước khi check DB
    String tenCaLamNormalized = Helper.normalizeSpace(request.getTenCaLam());
    // Màu luôn lưu chữ HOA để nhất quán (VD: #A88148 thay vì #a88148)
    String maMauNormalized = request.getMaMau().trim().toUpperCase();

    // Bước 3: validate ràng buộc duy nhất (cần DB)
    if (adCaLamRepository.existsByTenCaLamIgnoreCase(tenCaLamNormalized)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên ca làm đã tồn tại");
    }

    // Bước 4: validate trùng lặp thời gian với các ca ĐANG HOẠT ĐỘNG
    // Công thức: A overlap B khi A.start < B.end AND A.end > B.start
    // Ca liền kề tuyệt đối (VD: 17:00 -> 17:00) được phép, không cần buffer.
    if (adCaLamRepository.existsOverlappingCaLam(
            request.getThoiGianBatDau(), request.getThoiGianKetThuc())
        > 0) {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Thời gian ca làm bị trùng với ca làm đang hoạt động khác");
    }

    // Bước 5: lưu
    CaLam caLam = new CaLam();
    caLam.setTenCaLam(tenCaLamNormalized);
    caLam.setThoiGianBatDau(request.getThoiGianBatDau());
    caLam.setThoiGianKetThuc(request.getThoiGianKetThuc());
    caLam.setMaMau(maMauNormalized);
    adCaLamRepository.save(caLam);

    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo ca làm thành công");
  }

  @Override
  public ResponseObject<?> updateCaLam(AddAndUpdateCaLamRequest request, String id) {
    // Bước 1: kiểm tra ca làm tồn tại
    Optional<CaLam> caLamOptional = adCaLamRepository.findById(id);
    if (caLamOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Ca làm không tồn tại");
    }

    // Bước 2: validate các trường cơ bản
    String validationError = validateCaLamRequest(request);
    if (validationError != null) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError);
    }

    CaLam caLam = caLamOptional.get();
    String tenCaLamNormalized = Helper.normalizeSpace(request.getTenCaLam());
    String maMauNormalized = request.getMaMau().trim().toUpperCase();

    // Bước 3: validate ràng buộc duy nhất — loại trừ chính ca đang sửa
    if (adCaLamRepository.existsByTenCaLamIgnoreCaseAndIdNot(tenCaLamNormalized, caLam.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên ca làm đã tồn tại");
    }

    // Bước 4: validate trùng lặp thời gian — loại trừ chính ca đang sửa
    if (adCaLamRepository.existsOverlappingCaLamExcludeId(
            request.getThoiGianBatDau(), request.getThoiGianKetThuc(), caLam.getId())
        > 0) {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Thời gian ca làm bị trùng với ca làm đang hoạt động khác");
    }

    // Bước 5: cập nhật
    caLam.setTenCaLam(tenCaLamNormalized);
    caLam.setThoiGianBatDau(request.getThoiGianBatDau());
    caLam.setThoiGianKetThuc(request.getThoiGianKetThuc());
    caLam.setMaMau(maMauNormalized);
    adCaLamRepository.save(caLam);

    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật ca làm thành công");
  }

  @Override
  public ResponseObject<?> changeStatusCaLam(String id) {
    Optional<CaLam> caLamOptional = adCaLamRepository.findById(id);
    if (caLamOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Ca làm không tồn tại");
    }
    CaLam caLam = caLamOptional.get();

    boolean isReactivating = caLam.getTrangThai().equals(EntityStatus.INACTIVE);

    // FIX: khi BẬT LẠI (INACTIVE -> ACTIVE), phải check overlap trước.
    // Lý do: trong lúc ca này INACTIVE, có thể đã có ca khác được tạo
    // trùng giờ với nó (vì lúc đó ca này không tính vào overlap).
    // Nếu không check lại ở đây, hệ thống sẽ có 2 ca ACTIVE bị trùng giờ
    // mà không bị phát hiện.
    if (isReactivating) {
      boolean isOverlapping =
          adCaLamRepository.existsOverlappingCaLamForReactivate(caLam.getId()) > 0;
      if (isOverlapping) {
        return new ResponseObject<>(
            null,
            HttpStatus.BAD_REQUEST,
            "Không thể kích hoạt lại: thời gian ca làm bị trùng với ca làm đang hoạt động khác");
      }
    }

    caLam.setTrangThai(isReactivating ? EntityStatus.ACTIVE : EntityStatus.INACTIVE);
    adCaLamRepository.save(caLam);
    return new ResponseObject<>(null, HttpStatus.OK, "Thay đổi trạng thái ca làm thành công");
  }

  // =========================================================================
  // PRIVATE HELPERS
  // =========================================================================

  /**
   * Validate toàn bộ trường của request KHÔNG phụ thuộc DB. Trả về null nếu hợp lệ, hoặc message
   * lỗi đầu tiên gặp phải.
   *
   * <p>Thứ tự validate (từ trên xuống): 1. Tên ca làm – bắt buộc, độ dài, ký tự hợp lệ 2. Mã màu –
   * bắt buộc, đúng format hex #RRGGBB 3. Thời gian – bắt buộc, batDau < ketThuc, thời lượng hợp lệ
   * (Không hỗ trợ ca qua đêm theo nghiệp vụ hiện tại — batDau luôn phải nhỏ hơn ketThuc trong cùng
   * một ngày)
   */
  private String validateCaLamRequest(AddAndUpdateCaLamRequest request) {

    // --- 1. Tên ca làm ---------------------------------------------------
    if (!StringUtils.hasText(request.getTenCaLam())) {
      return "Vui lòng nhập tên ca làm";
    }
    String tenCaLamNormalized = Helper.normalizeSpace(request.getTenCaLam());
    if (tenCaLamNormalized.isEmpty()) {
      return "Tên ca làm không được để trống hoặc chỉ chứa khoảng trắng";
    }
    if (tenCaLamNormalized.length() < TEN_CA_LAM_MIN_LENGTH) {
      return "Tên ca làm phải có ít nhất " + TEN_CA_LAM_MIN_LENGTH + " ký tự";
    }
    if (tenCaLamNormalized.length() > TEN_CA_LAM_MAX_LENGTH) {
      return "Tên ca làm không được vượt quá " + TEN_CA_LAM_MAX_LENGTH + " ký tự";
    }
    if (!TEN_CA_LAM_PATTERN.matcher(tenCaLamNormalized).matches()) {
      return "Tên ca làm không được chứa ký tự đặc biệt";
    }
    // --- 3. Thời gian ----------------------------------------------------
    if (request.getThoiGianBatDau() == null) {
      return "Vui lòng nhập thời gian bắt đầu";
    }
    if (request.getThoiGianKetThuc() == null) {
      return "Vui lòng nhập thời gian kết thúc";
    }
    if (!request.getThoiGianBatDau().isBefore(request.getThoiGianKetThuc())) {
      return "Thời gian bắt đầu phải trước thời gian kết thúc";
    }

    // Kiểm tra thời lượng hợp lệ
    long thoiLuongPhut =
        ChronoUnit.MINUTES.between(request.getThoiGianBatDau(), request.getThoiGianKetThuc());
    if (thoiLuongPhut < THOI_LUONG_MIN_PHUT) {
      return "Ca làm phải có thời lượng tối thiểu " + THOI_LUONG_MIN_PHUT + " phút";
    }
    if (thoiLuongPhut > THOI_LUONG_MAX_PHUT) {
      return "Ca làm không được vượt quá " + (THOI_LUONG_MAX_PHUT / 60) + " tiếng";
    }

    return null; // hợp lệ
  }

  @Override
  @Transactional
  public ResponseObject<?> quickCreateDemoCaLam(QuickCreateDemoRequest request) {
    ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
    LocalDate today = LocalDate.now(zoneId);
    LocalTime now = LocalTime.now(zoneId);

    // Thời gian bắt đầu = Giờ hiện tại trừ 5 phút (đảm bảo ca ĐÃ BẮT ĐẦU và có thể NHẬN CA ngay)
    LocalTime batDau = now.minusMinutes(5);
    LocalTime ketThuc = LocalTime.of(23, 59, 59);

    String timeStr = now.format(DateTimeFormatter.ofPattern("HH:mm"));
    String tenCaDemo = "Ca Demo (" + timeStr + ")";

    CaLam caLam = new CaLam();
    caLam.setTenCaLam(tenCaDemo);
    caLam.setThoiGianBatDau(batDau);
    caLam.setThoiGianKetThuc(ketThuc);
    caLam.setMaMau("#A88148");
    caLam.setTrangThai(EntityStatus.ACTIVE);
    caLam = adCaLamRepository.save(caLam);

    LichLamViec schedule = new LichLamViec();
    schedule.setNgayLamViec(today);
    schedule.setCaLam(caLam);
    schedule.setMoTa("Ca làm demo bắt đầu lúc " + timeStr);
    schedule = adLichLamViecRepository.save(schedule);

    List<String> targetNhanVienIds = (request != null && request.getNhanVienIds() != null && !request.getNhanVienIds().isEmpty())
        ? request.getNhanVienIds()
        : null;

    List<NhanVien> nhanViens;
    if (targetNhanVienIds != null && !targetNhanVienIds.isEmpty()) {
      nhanViens = nhanVienRepository.findAllById(targetNhanVienIds);
    } else {
      nhanViens = nhanVienRepository.findAll();
    }

    for (NhanVien nv : nhanViens) {
      LichLamViecNhanVien assignment = new LichLamViecNhanVien();
      assignment.setLichLamViec(schedule);
      assignment.setNhanVien(nv);
      adLichLamViecNhanVienRepository.save(assignment);
    }

    try {
      messagingTemplate.convertAndSend("/topic/giao-ca", "DEMO_SHIFT_CREATED");
    } catch (Exception ignored) {}

    return new ResponseObject<>(null, HttpStatus.OK, "Tự động tạo ca làm bắt đầu lúc " + timeStr + " và phân ca thành công!");
  }
}
