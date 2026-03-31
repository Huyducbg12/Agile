package udpm.hn.banmaytinh.core.admin.hoadon.model.response;

import java.math.BigDecimal;

public interface ADHoaDonChiTietResponse {

    String getId();

    String getMaHoaDonChiTiet();

    String getMaSanPhamChiTiet();

    String getTenSanPham();

    String getImei();

    Integer getSoLuong();

    BigDecimal getGia();

    BigDecimal getTongTien();

    Integer getTrangThai();
}
