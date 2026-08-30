package udpm.hn.server.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.TrangThaiDanhGia;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(
    name = "danh_gia",
    uniqueConstraints =
        // Mỗi lần mua đánh giá một lần: cùng khách, cùng sản phẩm nhưng khác đơn thì vẫn
        // được đánh giá tiếp. Đổi index này phải chạy tay vì ddl-auto=update không xoá index cũ.
        @UniqueConstraint(
            name = "uq_dg_kh_sp_hd",
            columnNames = {"khach_hang_id", "san_pham_id", "hoa_don_id"}))
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DanhGia extends PrimaryEntity implements Serializable {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "san_pham_id", nullable = false)
  SanPham sanPham;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "khach_hang_id", nullable = false)
  KhachHang khachHang;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "hoa_don_id", nullable = false)
  HoaDon hoaDon;

  @Column(name = "so_sao", nullable = false)
  Integer soSao;

  @Column(name = "noi_dung", columnDefinition = "TEXT", nullable = false)
  String noiDung;

  @Column(name = "trang_thai_danh_gia")
  @Enumerated(EnumType.STRING)
  TrangThaiDanhGia trangThaiDanhGia;

  @Column(name = "ai_ket_qua", length = 20)
  String aiKetQua;

  @Column(name = "ai_ly_do", columnDefinition = "TEXT")
  String aiLyDo;

  @Column(name = "phan_hoi_admin", columnDefinition = "TEXT")
  String phanHoiAdmin;

  @Column(name = "ngay_phan_hoi")
  Long ngayPhanHoi;

  @OneToMany(mappedBy = "danhGia", cascade = CascadeType.ALL, orphanRemoval = true)
  List<HinhAnh> anhList = new ArrayList<>();
}
