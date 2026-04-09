package udpm.hn.banmaytinh.core.admin.phieugiamgia.model.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PhieuGiamGiaResponse {

    String getId();

    Integer getOrderNumber();

    String getMaPhieuGiamGia();

    String getTenPhieu();

    String getLoaiPhieu();

    BigDecimal getPhanTramGiamGia();

    BigDecimal getSoTienGiam();

    BigDecimal getGiamToiDa();

    LocalDateTime getNgayBatDau();

    LocalDateTime getNgayKetThuc();

    Integer getStatus();

    Long getCreatedDate();
}
