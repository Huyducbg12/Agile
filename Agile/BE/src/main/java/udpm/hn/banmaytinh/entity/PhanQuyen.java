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
@Table(name = "phan_quyen")
public class PhanQuyen extends PrimaryEntity implements Serializable {

    @Column(name = "ma_phan_quyen", length = EntityProperties.LENGTH_CODE)
    private String maPhanQuyen;

    @Column(name = "quyen_han", length = EntityProperties.LENGTH_NAME)
    private String quyenHan;

    @Column(name = "mo_ta", length = EntityProperties.LENGTH_DESCRIPTION)
    private String moTa;
}
