package udpm.hn.server.core.admin.giaoca.model.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LichSuHoatDongResponse {
  private String giaoCaId;

  // Employee Info
  private String tenNhanVien;
  private String maNhanVien;
  private String anhNhanVien;

  // Shift Info
  private String tenCaLam;
  private String thoiGianCaLam; // e.g. "Ca Tối (19:00 - 23:00)"

  // In/Out Times
  private LocalDateTime thoiGianVaoCa;
  private LocalDateTime thoiGianRaCa;

  // Late/Early Tracking
  private Integer soPhutDiMuon;
  private Integer soPhutRaSom;

  // Revenue
  private BigDecimal tongDoanhThu;
  private BigDecimal tienMat;
  private BigDecimal tienChuyenKhoan;

  // Handover Money
  private BigDecimal tienMatDauCa;
  private BigDecimal tienChuyenKhoanDauCa;
  private BigDecimal tienMatKetCa;
  private BigDecimal tienChuyenKhoanKetCa;

  private EntityTrangThaiGiaoCa trangThai;
  private String ghiChu;
}
