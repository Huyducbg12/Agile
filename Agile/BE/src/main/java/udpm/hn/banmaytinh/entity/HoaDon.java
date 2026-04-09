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
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Entity
@Table(name = "hoa_don")
public class HoaDon extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_nhan_vien")
    private NhanVien nhanVien;

    @ManyToOne
    @JoinColumn(name = "id_phieu_giam_gia")
    private PhieuGiamGia phieuGiamGia;

    @ManyToOne
    @JoinColumn(name = "id_khach_hang")
    private KhachHang khachHang;

    @ManyToOne
    @JoinColumn(name = "id_hinh_thuc_van_chuyen")
    private HinhThucVanChuyen hinhThucVanChuyen;

    @Column(name = "ma_hoa_don", length = EntityProperties.LENGTH_CODE)
    private String maHoaDon;

    @Column(name = "loai_don", length = EntityProperties.LENGTH_NAME)
    private String loaiDon;

    @Column(name = "phi_van_chuyen", precision = 18, scale = 2)
    private BigDecimal phiVanChuyen;

    @Column(name = "tong_tien", precision = 18, scale = 2)
    private BigDecimal tongTien;

    @Column(name = "tong_tien_sau_giam", precision = 18, scale = 2)
    private BigDecimal tongTienSauGiam;

    @Column(name = "ten_nguoi_nhan", length = EntityProperties.LENGTH_NAME)
    private String tenNguoiNhan;

    @Column(name = "dia_chi_nguoi_nhan", length = EntityProperties.LENGTH_DESCRIPTION)
    private String diaChiNguoiNhan;

    @Column(name = "so_dien_thoai_nguoi_nhan", length = EntityProperties.LENGTH_CODE)
    private String soDienThoaiNguoiNhan;

    @Column(name = "ngay_thanh_toan")
    private LocalDateTime ngayThanhToan;

    @Column(name = "ghi_chu", length = EntityProperties.LENGTH_DESCRIPTION)
    private String ghiChu;
}
