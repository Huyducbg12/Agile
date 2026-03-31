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
@Table(name = "nhan_vien")
public class NhanVien extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_tai_khoan")
    private TaiKhoan taiKhoan;

    @Column(name = "ma_nhan_vien", length = EntityProperties.LENGTH_CODE)
    private String maNhanVien;

    @Column(name = "ten_nhan_vien", length = EntityProperties.LENGTH_NAME)
    private String tenNhanVien;

    @Column(name = "cccd", length = EntityProperties.LENGTH_CODE)
    private String cccd;

    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;

    @Column(name = "que_quan", length = EntityProperties.LENGTH_NAME)
    private String queQuan;

    @Column(name = "gioi_tinh", length = 20)
    private String gioiTinh;

    @Column(name = "email", length = EntityProperties.LENGTH_NAME)
    private String email;

    @Column(name = "chuc_vu", length = EntityProperties.LENGTH_NAME)
    private String chucVu;

    @Column(name = "tai_khoan_text", length = EntityProperties.LENGTH_NAME)
    private String taiKhoanText;

    @Column(name = "mat_khau_text", length = EntityProperties.LENGTH_NAME)
    private String matKhauText;

    @Column(name = "anh_nhan_vien", length = EntityProperties.LENGTH_PICTURE)
    private String anhNhanVien;

    @Column(name = "so_dien_thoai", length = EntityProperties.LENGTH_CODE)
    private String soDienThoai;
}
