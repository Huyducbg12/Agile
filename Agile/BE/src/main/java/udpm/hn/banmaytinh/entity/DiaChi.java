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
@Table(name = "dia_chi")
public class DiaChi extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_khach_hang")
    private KhachHang khachHang;

    @ManyToOne
    @JoinColumn(name = "id_nhan_vien")
    private NhanVien nhanVien;

    @Column(name = "ma_dia_chi", length = EntityProperties.LENGTH_CODE)
    private String maDiaChi;

    @Column(name = "thanh_pho_tinh", length = EntityProperties.LENGTH_NAME)
    private String thanhPhoTinh;

    @Column(name = "phuong_xa", length = EntityProperties.LENGTH_NAME)
    private String phuongXa;

    @Column(name = "dia_chi_chi_tiet", length = EntityProperties.LENGTH_DESCRIPTION)
    private String diaChiChiTiet;
}
