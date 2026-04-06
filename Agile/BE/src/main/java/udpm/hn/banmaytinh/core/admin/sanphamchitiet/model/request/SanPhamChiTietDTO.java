package udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SanPhamChiTietDTO {

    private String id;

    private String ma;

    private String sanPhamId;

    private String imeiId;

    private String anhSanPhamId;

    private String mauSacId;

    private String ramId;

    private String oCungId;

    private String chatLieuId;

    private String gpuId;

    private String cpuId;

    private BigDecimal giaBan;

    private Integer soLuong;

    private String ghiChu;
}
