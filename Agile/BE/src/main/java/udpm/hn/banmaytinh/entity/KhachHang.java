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
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Entity
@Table(name = "khach_hang")
public class KhachHang extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_tai_khoan")
    private TaiKhoan taiKhoan;

    @Column(name = "ma_khach_hang", length = EntityProperties.LENGTH_CODE)
    private String maKhachHang;

    @Column(name = "ten_khach_hang", length = EntityProperties.LENGTH_NAME)
    private String tenKhachHang;

    @Column(name = "email", length = EntityProperties.LENGTH_NAME)
    private String email;

    @Column(name = "gioi_tinh", length = 20)
    private String gioiTinh;

    @Column(name = "sdt", length = EntityProperties.LENGTH_CODE)
    private String sdt;

    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;

    @Column(name = "hinh_anh", length = EntityProperties.LENGTH_PICTURE)
    private String hinhAnh;

    @Column(name = "ghi_chu", length = EntityProperties.LENGTH_DESCRIPTION)
    private String ghiChu;
}
