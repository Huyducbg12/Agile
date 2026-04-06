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

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Entity
@Table(name = "san_pham")
public class SanPham extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_man_hinh")
    private ManHinh manHinh;

    @ManyToOne
    @JoinColumn(name = "id_thuong_hieu")
    private ThuongHieu thuongHieu;

    @ManyToOne
    @JoinColumn(name = "id_pin")
    private Pin pin;

    @ManyToOne
    @JoinColumn(name = "id_cong_ket_noi")
    private CongKetNoi congKetNoi;

    @ManyToOne
    @JoinColumn(name = "id_he_dieu_hanh")
    private HeDieuHanh heDieuHanh;

    @Column(name = "ten_san_pham", length = EntityProperties.LENGTH_NAME)
    private String tenSanPham;

    @Column(name = "ma", length = EntityProperties.LENGTH_CODE)
    private String ma;
}
