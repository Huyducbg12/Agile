package udpm.hn.banmaytinh.core.admin.banhang.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ADBanHangVoucherResponse {

    private String id;

    private String maPhieuGiamGia;

    private String tenPhieu;

    private String loaiPhieu;

    private BigDecimal giaTriGiam;

    private BigDecimal giamToiDa;

    private BigDecimal giaTriDuKienGiam;

    private LocalDateTime ngayBatDau;

    private LocalDateTime ngayKetThuc;

    private boolean caNhan;
}
