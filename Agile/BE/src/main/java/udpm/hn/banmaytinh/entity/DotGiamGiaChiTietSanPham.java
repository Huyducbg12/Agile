package udpm.hn.banmaytinh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Entity
@Table(name = "dot_giam_gia_chi_tiet_san_pham")
public class DotGiamGiaChiTietSanPham extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_san_pham_chi_tiet")
    private SanPhamChiTiet sanPhamChiTiet;

    @ManyToOne
    @JoinColumn(name = "id_dot_giam_gia")
    private DotGiamGia dotGiamGia;

    @Column(name = "ma_dot_giam_gia_chi_tiet", length = EntityProperties.LENGTH_CODE)
    private String maDotGiamGiaChiTiet;

    @Column(name = "gia_truoc_khi_giam", precision = 18, scale = 2)
    private BigDecimal giaTruocKhiGiam;

    @Column(name = "gia_sau_khi_giam", precision = 18, scale = 2)
    private BigDecimal giaSauKhiGiam;

    @Column(name = "ghi_chu", length = EntityProperties.LENGTH_DESCRIPTION)
    private String ghiChu;
}
