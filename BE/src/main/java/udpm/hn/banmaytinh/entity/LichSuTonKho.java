package udpm.hn.banmaytinh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import udpm.hn.banmaytinh.infrastructure.constant.InventoryChangeType;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Entity
@Table(name = "lich_su_ton_kho")
public class LichSuTonKho extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_san_pham_chi_tiet")
    private SanPhamChiTiet sanPhamChiTiet;

    @ManyToOne
    @JoinColumn(name = "id_tai_khoan")
    private TaiKhoan taiKhoan;

    @Column(name = "ma_lich_su", length = EntityProperties.LENGTH_CODE)
    private String maLichSu;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_bien_dong", length = 20)
    private InventoryChangeType loaiBienDong;

    @Column(name = "so_luong_truoc")
    private Integer soLuongTruoc;

    @Column(name = "so_luong_thay_doi")
    private Integer soLuongThayDoi;

    @Column(name = "so_luong_sau")
    private Integer soLuongSau;

    @Column(name = "ly_do", length = EntityProperties.LENGTH_NAME)
    private String lyDo;

    @Column(name = "ma_tham_chieu", length = EntityProperties.LENGTH_CODE)
    private String maThamChieu;

    @Column(name = "ghi_chu", length = EntityProperties.LENGTH_DESCRIPTION)
    private String ghiChu;

    @Column(name = "ten_nguoi_thuc_hien", length = EntityProperties.LENGTH_NAME)
    private String tenNguoiThucHien;

    @Column(name = "thoi_gian_thuc_hien")
    private LocalDateTime thoiGianThucHien;
}
