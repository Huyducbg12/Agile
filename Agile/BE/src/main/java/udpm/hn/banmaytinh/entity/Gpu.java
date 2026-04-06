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
@Table(name = "gpu")
public class Gpu extends PrimaryEntity implements Serializable {

    @Column(name = "ma_gpu", length = EntityProperties.LENGTH_CODE)
    private String maGpu;

    @Column(name = "dong_gpu", length = EntityProperties.LENGTH_NAME)
    private String dongGpu;

    @Column(name = "hang_gpu", length = EntityProperties.LENGTH_NAME)
    private String hangGpu;

    @Column(name = "ten_gpu", length = EntityProperties.LENGTH_NAME)
    private String tenGpu;

    @Column(name = "the_he", length = EntityProperties.LENGTH_NAME)
    private String theHe;

    @Column(name = "nam_ra_mat")
    private Integer namRaMat;

    @Column(name = "mau_gpu", length = EntityProperties.LENGTH_NAME)
    private String mauGpu;

    @Column(name = "ghi_chu", length = EntityProperties.LENGTH_DESCRIPTION)
    private String ghiChu;
}
