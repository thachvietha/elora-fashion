package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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
@Table(name = "phien_chat_ai")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhienChatAi extends PrimaryEntity implements Serializable {

    @Column(name = "ten_phien_chat")
    String tenPhienChat;

    @Column(name = "lan_cuoi_hoat_dong")
    Long lanCuoiHoatDong;

    @JoinColumn(name = "khach_hang_id")
    @ManyToOne
    KhachHang khachHang;
}
