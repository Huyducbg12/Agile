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
@Table(name = "pin")
public class Pin extends PrimaryEntity implements Serializable {

    @Column(name = "ma_pin", length = EntityProperties.LENGTH_CODE)
    private String maPin;

    @Column(name = "hang_pin", length = EntityProperties.LENGTH_NAME)
    private String hangPin;

    @Column(name = "ten_pin", length = EntityProperties.LENGTH_NAME)
    private String tenPin;

    @Column(name = "cong_nghe_sac", length = EntityProperties.LENGTH_NAME)
    private String congNgheSac;

    @Column(name = "dung_luong_pin", length = EntityProperties.LENGTH_NAME)
    private String dungLuongPin;

    @Column(name = "ghi_chu", length = EntityProperties.LENGTH_DESCRIPTION)
    private String ghiChu;
}
