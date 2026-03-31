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
@Table(name = "ram")
public class Ram extends PrimaryEntity implements Serializable {

    @Column(name = "ma_ram", length = EntityProperties.LENGTH_CODE)
    private String maRam;

    @Column(name = "ten_ram", length = EntityProperties.LENGTH_NAME)
    private String tenRam;

    @Column(name = "thuong_hieu", length = EntityProperties.LENGTH_NAME)
    private String thuongHieu;

    @Column(name = "loai_ram", length = EntityProperties.LENGTH_NAME)
    private String loaiRam;

    @Column(name = "dung_luong", length = EntityProperties.LENGTH_NAME)
    private String dungLuong;

    @Column(name = "toc_do_bus", length = EntityProperties.LENGTH_NAME)
    private String tocDoBus;

    @Column(name = "so_khe")
    private Integer soKhe;

    @Column(name = "mo_ta", length = EntityProperties.LENGTH_DESCRIPTION)
    private String moTa;
}
