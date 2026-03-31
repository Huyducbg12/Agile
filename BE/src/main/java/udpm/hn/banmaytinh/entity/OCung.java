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
@Table(name = "o_cung")
public class OCung extends PrimaryEntity implements Serializable {

    @Column(name = "ma_o_cung", length = EntityProperties.LENGTH_CODE)
    private String maOCung;

    @Column(name = "ten_o_cung", length = EntityProperties.LENGTH_NAME)
    private String tenOCung;

    @Column(name = "thuong_hieu", length = EntityProperties.LENGTH_NAME)
    private String thuongHieu;

    @Column(name = "loai_o_cung", length = EntityProperties.LENGTH_NAME)
    private String loaiOCung;

    @Column(name = "kieu_ket_noi", length = EntityProperties.LENGTH_NAME)
    private String kieuKetNoi;

    @Column(name = "dung_luong", length = EntityProperties.LENGTH_NAME)
    private String dungLuong;

    @Column(name = "toc_do_doc", length = EntityProperties.LENGTH_NAME)
    private String tocDoDoc;

    @Column(name = "toc_do_ghi", length = EntityProperties.LENGTH_NAME)
    private String tocDoGhi;

    @Column(name = "bo_nho_dem", length = EntityProperties.LENGTH_NAME)
    private String boNhoDem;

    @Column(name = "kich_thuoc", length = EntityProperties.LENGTH_NAME)
    private String kichThuoc;

    @Column(name = "mo_ta", length = EntityProperties.LENGTH_DESCRIPTION)
    private String moTa;
}
