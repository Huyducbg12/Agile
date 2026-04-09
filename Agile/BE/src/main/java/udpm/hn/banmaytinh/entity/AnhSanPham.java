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
@Table(name = "anh_san_pham")
public class AnhSanPham extends PrimaryEntity implements Serializable {
/// ////
    @Column(name = "ma_anh_san_pham", length = EntityProperties.LENGTH_CODE)
    private String maAnhSanPham;

    @Column(name = "thu_tu")
    private Integer thuTu;

    @Column(name = "duong_dan_anh", length = EntityProperties.LENGTH_PICTURE)
    private String duongDanAnh;
}
