package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien;
import udpm.hn.server.infrastructure.listener.CreateThoiGianHanhDongListener;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "lich_su_hoa_don")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(CreateThoiGianHanhDongListener.class)
public class LichSuHoaDon  extends PrimaryEntity implements Serializable {

        @Column(name = "hanh_dong")
        String hanhDong;
    @Column(name = "ghi_chu")
    String ghiChu;


        @Column(name = "thoi_gian_hanh_dong")
    LocalDateTime thoiGianHanhDong;

@JoinColumn(name = "hoa_don_id")
    @ManyToOne
    HoaDon hoaDon;

    @Column(name = "ten_nguoi_thuc_hien")   //thêm erd
    String tenNguoiThucHien;

    @Column(name = "loai_nguoi_thuc_hien")
    @Enumerated(EnumType.STRING)
    EntityLoaiNguoiThucHien loaiNguoiThucHien;   //thêm erd

}
