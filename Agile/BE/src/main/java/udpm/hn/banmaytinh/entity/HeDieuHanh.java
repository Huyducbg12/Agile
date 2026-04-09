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
@Table(name = "he_dieu_hanh")
public class HeDieuHanh extends PrimaryEntity implements Serializable {

    @Column(name = "ma_he_dieu_hanh", length = EntityProperties.LENGTH_CODE)
    private String maHeDieuHanh;

    @Column(name = "he_dieu_hanh", length = EntityProperties.LENGTH_NAME)
    private String heDieuHanh;

    @Column(name = "phien_ban", length = EntityProperties.LENGTH_NAME)
    private String phienBan;
}
