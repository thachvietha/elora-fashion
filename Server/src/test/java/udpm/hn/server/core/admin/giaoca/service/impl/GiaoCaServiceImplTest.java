package udpm.hn.server.core.admin.giaoca.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import udpm.hn.server.core.admin.giaoca.model.request.ForceCloseRequest;
import udpm.hn.server.core.admin.giaoca.model.request.KetCaRequest;
import udpm.hn.server.core.admin.giaoca.model.response.GiaoCaResponse;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.GiaoCa;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.GiaoCaRepository;
import udpm.hn.server.repository.HoaDonRepository;
import udpm.hn.server.repository.LichLamViecNhanVienRepository;
import udpm.hn.server.repository.LichLamViecRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.repository.PhanCongChatRepository;
import udpm.hn.server.repository.PhienChatRepository;
import udpm.hn.server.repository.TinNhanAnhRepository;
import udpm.hn.server.repository.TinNhanRepository;

@ExtendWith(MockitoExtension.class)
class GiaoCaServiceImplTest {

  private static final String NHAN_VIEN_ID = "nhan-vien-1";
  private static final String GIAO_CA_ID = "giao-ca-1";

  @Mock private GiaoCaRepository giaoCaRepository;
  @Mock private NhanVienRepository nhanVienRepository;
  @Mock private HoaDonRepository hoaDonRepository;
  @Mock private LichLamViecRepository lichLamViecRepository;
  @Mock private LichLamViecNhanVienRepository lichLamViecNhanVienRepository;
  @Mock private PhienChatRepository phienChatRepository;
  @Mock private PhanCongChatRepository phanCongChatRepository;
  @Mock private TinNhanRepository tinNhanRepository;
  @Mock private TinNhanAnhRepository tinNhanAnhRepository;
  @Mock private SimpMessagingTemplate messagingTemplate;

  @InjectMocks private GiaoCaServiceImpl service;

  @Test
  void ketCa_includesOpeningCashInSystemCashAndHandover() {
    GiaoCa giaoCa = activeShift();
    giaoCa.setTienDauCa(new BigDecimal("100000"));

    when(giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(
            NHAN_VIEN_ID, EntityTrangThaiGiaoCa.DANG_LAM))
        .thenReturn(Optional.of(giaoCa));
    when(hoaDonRepository.countPendingCounterBills(
            EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE))
        .thenReturn(0L);
    when(hoaDonRepository.sumTienThanhToanByTimeRangeAndNhanVienAndHinhThucThucTe(
            any(LocalDateTime.class),
            any(LocalDateTime.class),
            eq(NHAN_VIEN_ID),
            eq(EntityHinhThucThucTe.TIEN_MAT)))
        .thenReturn(new BigDecimal("50000"));
    when(hoaDonRepository.sumTienThanhToanByTimeRangeAndNhanVienAndHinhThucThucTe(
            any(LocalDateTime.class),
            any(LocalDateTime.class),
            eq(NHAN_VIEN_ID),
            eq(EntityHinhThucThucTe.CHUYEN_KHOAN)))
        .thenReturn(new BigDecimal("20000"));
    when(phanCongChatRepository.findAssignmentsOverlappingShift(
            eq(NHAN_VIEN_ID), any(LocalDateTime.class), any(LocalDateTime.class)))
        .thenReturn(List.of());

    KetCaRequest request = new KetCaRequest();
    request.setTienMatThucTe(new BigDecimal("150000"));
    request.setTienChuyenKhoanThucTe(new BigDecimal("20000"));
    request.setGhiChu("Đủ tiền");

    ResponseObject<GiaoCaResponse> result = service.ketCa(NHAN_VIEN_ID, request);

    assertEquals(HttpStatus.OK, result.getStatus());
    assertEquals(new BigDecimal("150000"), result.getData().getTienMatHeThong());
    assertEquals(new BigDecimal("150000"), giaoCa.getTienMatHeThong());
    assertEquals(new BigDecimal("150000"), giaoCa.getTienMatBanGiao());
    assertEquals(EntityTrangThaiGiaoCa.DA_KET_CA, giaoCa.getTrangThaiGiaoCa());
    assertNotNull(giaoCa.getThoiGianKetThucCa());
    assertTrue(giaoCa.getDaXemKetCa());
    verify(giaoCaRepository).save(giaoCa);
  }

  @Test
  void ketCa_rejectsWhenActiveCounterBillsArePending() {
    GiaoCa giaoCa = activeShift();
    when(giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(
            NHAN_VIEN_ID, EntityTrangThaiGiaoCa.DANG_LAM))
        .thenReturn(Optional.of(giaoCa));
    when(hoaDonRepository.countPendingCounterBills(
            EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE))
        .thenReturn(2L);

    KetCaRequest request = new KetCaRequest();
    request.setTienMatThucTe(BigDecimal.ZERO);
    request.setTienChuyenKhoanThucTe(BigDecimal.ZERO);

    AppException exception =
        assertThrows(AppException.class, () -> service.ketCa(NHAN_VIEN_ID, request));

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    assertTrue(exception.getMessage().contains("Còn 2 hóa đơn"));
    assertEquals(EntityTrangThaiGiaoCa.DANG_LAM, giaoCa.getTrangThaiGiaoCa());
    verify(giaoCaRepository, never()).save(any(GiaoCa.class));
    verifyNoInteractions(phanCongChatRepository, messagingTemplate);
  }

  @Test
  void xacNhanDaXem_rejectsShiftOwnedByAnotherEmployee() {
    when(giaoCaRepository.findByIdAndNhanVien_Id(GIAO_CA_ID, NHAN_VIEN_ID))
        .thenReturn(Optional.empty());

    AppException exception =
        assertThrows(
            AppException.class,
            () -> service.xacNhanDaXemKetCa(GIAO_CA_ID, NHAN_VIEN_ID));

    assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    verify(giaoCaRepository, never()).save(any(GiaoCa.class));
  }

  @Test
  void xacNhanDaXem_rejectsShiftThatHasNotEnded() {
    GiaoCa giaoCa = activeShift();
    when(giaoCaRepository.findByIdAndNhanVien_Id(GIAO_CA_ID, NHAN_VIEN_ID))
        .thenReturn(Optional.of(giaoCa));

    AppException exception =
        assertThrows(
            AppException.class,
            () -> service.xacNhanDaXemKetCa(GIAO_CA_ID, NHAN_VIEN_ID));

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    assertFalse(Boolean.TRUE.equals(giaoCa.getDaXemKetCa()));
    verify(giaoCaRepository, never()).save(any(GiaoCa.class));
  }

  @Test
  void xacNhanDaXem_marksOwnedEndedShiftAsSeen() {
    GiaoCa giaoCa = activeShift();
    giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DA_KET_CA);
    giaoCa.setDaXemKetCa(false);
    when(giaoCaRepository.findByIdAndNhanVien_Id(GIAO_CA_ID, NHAN_VIEN_ID))
        .thenReturn(Optional.of(giaoCa));

    ResponseObject<?> result = service.xacNhanDaXemKetCa(GIAO_CA_ID, NHAN_VIEN_ID);

    assertEquals(HttpStatus.OK, result.getStatus());
    assertTrue(giaoCa.getDaXemKetCa());
    verify(giaoCaRepository).save(giaoCa);
  }

  @ParameterizedTest
  @EnumSource(
      value = EntityTrangThaiGiaoCa.class,
      names = "DANG_LAM",
      mode = EnumSource.Mode.EXCLUDE)
  void forceClose_rejectsEveryStatusExceptDangLam(EntityTrangThaiGiaoCa status) {
    GiaoCa giaoCa = activeShift();
    giaoCa.setTrangThaiGiaoCa(status);
    when(giaoCaRepository.findById(GIAO_CA_ID)).thenReturn(Optional.of(giaoCa));

    ForceCloseRequest request = forceCloseRequest();

    AppException exception = assertThrows(AppException.class, () -> service.forceClose(request));

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    assertEquals(status, giaoCa.getTrangThaiGiaoCa());
    verify(giaoCaRepository, never()).save(any(GiaoCa.class));
  }

  @Test
  void forceClose_closesDangLamShiftAndMarksItAsForced() {
    GiaoCa giaoCa = activeShift();
    giaoCa.setTienDauCa(new BigDecimal("100000"));
    when(giaoCaRepository.findById(GIAO_CA_ID)).thenReturn(Optional.of(giaoCa));
    when(hoaDonRepository.sumTienThanhToanByTimeRangeAndNhanVienAndHinhThucThucTe(
            any(LocalDateTime.class),
            any(LocalDateTime.class),
            eq(NHAN_VIEN_ID),
            eq(EntityHinhThucThucTe.TIEN_MAT)))
        .thenReturn(new BigDecimal("50000"));
    when(hoaDonRepository.sumTienThanhToanByTimeRangeAndNhanVienAndHinhThucThucTe(
            any(LocalDateTime.class),
            any(LocalDateTime.class),
            eq(NHAN_VIEN_ID),
            eq(EntityHinhThucThucTe.CHUYEN_KHOAN)))
        .thenReturn(BigDecimal.ZERO);
    when(phanCongChatRepository.findAssignmentsOverlappingShift(
            eq(NHAN_VIEN_ID), any(LocalDateTime.class), any(LocalDateTime.class)))
        .thenReturn(List.of());

    ResponseObject<?> result = service.forceClose(forceCloseRequest());

    assertEquals(HttpStatus.OK, result.getStatus());
    assertEquals(EntityTrangThaiGiaoCa.DA_KET_CA, giaoCa.getTrangThaiGiaoCa());
    assertEquals(new BigDecimal("150000"), giaoCa.getTienMatHeThong());
    assertEquals("Quản lý yêu cầu đóng ca", giaoCa.getGhiChu());
    assertTrue(giaoCa.getKetCaBatBuoc());
    assertFalse(giaoCa.getDaXemKetCa());
    verify(giaoCaRepository).save(giaoCa);
  }

  private GiaoCa activeShift() {
    NhanVien nhanVien = new NhanVien();
    nhanVien.setId(NHAN_VIEN_ID);

    GiaoCa giaoCa = new GiaoCa();
    giaoCa.setId(GIAO_CA_ID);
    giaoCa.setNhanVien(nhanVien);
    giaoCa.setThoiGianNhanCa(LocalDateTime.now().minusHours(1));
    giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DANG_LAM);
    return giaoCa;
  }

  private ForceCloseRequest forceCloseRequest() {
    ForceCloseRequest request = new ForceCloseRequest();
    request.setGiaoCaId(GIAO_CA_ID);
    request.setLyDo("Quản lý yêu cầu đóng ca");
    return request;
  }
}
