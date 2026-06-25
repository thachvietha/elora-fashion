package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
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
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiGui;

import java.io.Serializable;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "tin_nhan_ai")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TinNhanAi extends PrimaryEntity implements Serializable {

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_nguoi_gui")
    EntityLoaiNguoiGui loaiNguoiGui;

    @Lob
    @Column(name = "noi_dung", columnDefinition = "LONGTEXT")
    String noiDung;

    @JoinColumn(name = "phien_chat_ai_id")
    @ManyToOne
    PhienChatAi phienChatAi;
}
