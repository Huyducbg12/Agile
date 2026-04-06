package udpm.hn.banmaytinh.core.admin.banhang.model.response;

import java.math.BigDecimal;

public interface ADBanHangInvoiceResponse {

    String getId();

    String getMaHoaDon();

    String getLoaiDon();

    String getMaNhanVien();

    String getTenNhanVien();

    String getMaKhachHang();

    String getTenKhachHang();

    BigDecimal getTongTien();

    BigDecimal getTongTienSauGiam();

    BigDecimal getPhiVanChuyen();

    String getOrderStatus();

    Long getCreatedDate();
}
