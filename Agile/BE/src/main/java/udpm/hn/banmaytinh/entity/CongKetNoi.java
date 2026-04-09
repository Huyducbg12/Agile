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
@Table(name = "cong_ket_noi")
public class CongKetNoi extends PrimaryEntity implements Serializable {

    @Column(name = "ma_cong_ket_noi", length = EntityProperties.LENGTH_CODE)
    private String maCongKetNoi;

    @Column(name = "ten_cong_ket_noi", length = EntityProperties.LENGTH_NAME)
    private String tenCongKetNoi;

    @Column(name = "mo_ta", length = EntityProperties.LENGTH_DESCRIPTION)
    private String moTa;
}
