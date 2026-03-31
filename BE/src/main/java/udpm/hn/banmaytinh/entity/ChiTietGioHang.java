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
@Table(name = "chi_tiet_gio_hang")
public class ChiTietGioHang extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_gio_hang")
    private GioHang gioHang;

    @ManyToOne
    @JoinColumn(name = "id_san_pham_chi_tiet")
    private SanPhamChiTiet sanPhamChiTiet;

    @Column(name = "ma_chi_tiet_gio_hang", length = EntityProperties.LENGTH_CODE)
    private String maChiTietGioHang;

    @Column(name = "so_luong")
    private Integer soLuong;
}
