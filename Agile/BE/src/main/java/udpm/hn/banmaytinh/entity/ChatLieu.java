package udpm.hn.banmaytinh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.banmaytinh.entity.base.PrimaryEntity;
import udpm.hn.banmaytinh.infrastructure.constant.EntityProperties;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Entity
@Table(name = "chat_lieu")
public class ChatLieu extends PrimaryEntity implements Serializable {

    @Column(name = "ma_chat_lieu", length = EntityProperties.LENGTH_CODE)
    private String maChatLieu;

    @Column(name = "chat_lieu_vo_tren", length = EntityProperties.LENGTH_NAME)
    private String chatLieuVoTren;

    @Column(name = "chat_lieu_vo_duoi", length = EntityProperties.LENGTH_NAME)
    private String chatLieuVoDuoi;

    @Column(name = "chat_lieu_ban_phim", length = EntityProperties.LENGTH_NAME)
    private String chatLieuBanPhim;
}
