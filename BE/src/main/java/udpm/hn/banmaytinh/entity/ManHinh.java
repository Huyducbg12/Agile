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
@Table(name = "man_hinh")
public class ManHinh extends PrimaryEntity implements Serializable {

    @Column(name = "ma_man_hinh", length = EntityProperties.LENGTH_CODE)
    private String maManHinh;

    @Column(name = "ten_man_hinh", length = EntityProperties.LENGTH_NAME)
    private String tenManHinh;

    @Column(name = "kich_thuoc_man_hinh", length = EntityProperties.LENGTH_NAME)
    private String kichThuocManHinh;

    @Column(name = "cong_nghe_man_hinh", length = EntityProperties.LENGTH_NAME)
    private String congNgheManHinh;

    @Column(name = "chat_lieu_man_hinh", length = EntityProperties.LENGTH_NAME)
    private String chatLieuManHinh;

    @Column(name = "do_phan_giai", length = EntityProperties.LENGTH_NAME)
    private String doPhanGiai;

    @Column(name = "tan_so_quet", length = EntityProperties.LENGTH_NAME)
    private String tanSoQuet;
}
