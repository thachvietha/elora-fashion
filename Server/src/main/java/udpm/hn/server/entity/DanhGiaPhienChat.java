package udpm.hn.server.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;

import java.io.Serializable;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "danh_gia_phien_chat")
public class DanhGiaPhienChat extends PrimaryEntity implements Serializable {

    @Column(name = "diem_danh_gia")
    Integer diemDanhGia;

    @Column(name = "nhan_xet", columnDefinition = "TEXT")
    String nhanXet;

    @Column(name = "ngay_danh_gia")
    Long ngayDanhGia;

    @JoinColumn(name = "phien_chat_id")
    @OneToOne
    PhienChat phienChat;

    @JoinColumn(name = "khach_hang_id")
    @ManyToOne
    KhachHang khachHang;

}
