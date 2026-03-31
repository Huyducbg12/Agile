package udpm.hn.banmaytinh.core.admin.phieugiamgia.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PhieuGiamGiaDTO {

    private String id;

    private String maPhieuGiamGia;

    private String tenPhieu;

    private String loaiPhieu;

    private BigDecimal phanTramGiamGia;

    private BigDecimal soTienGiam;

    private BigDecimal giamToiDa;

    private LocalDateTime ngayBatDau;

    private LocalDateTime ngayKetThuc;

    private String ghiChu;
}
