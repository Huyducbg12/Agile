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
@Table(name = "tai_khoan")
public class TaiKhoan extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_phan_quyen")
    private PhanQuyen phanQuyen;

    @Column(name = "ma_tai_khoan", length = EntityProperties.LENGTH_CODE)
    private String maTaiKhoan;

    @Column(name = "ten_tai_khoan", length = EntityProperties.LENGTH_NAME)
    private String tenTaiKhoan;

    @Column(name = "mat_khau", length = EntityProperties.LENGTH_NAME)
    private String matKhau;
}
