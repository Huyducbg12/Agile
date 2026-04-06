package udpm.hn.banmaytinh.core.admin.hoadon.model.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ADHoaDonResponse {

    String getId();

    String getMaHoaDon();

    String getMaNhanVien();

    String getTenNhanVien();

    String getMaKhachHang();

    String getTenKhachHang();

    String getLoaiDon();

    Long getCreatedDate();

    BigDecimal getPhiVanChuyen();

    BigDecimal getTongTien();

    BigDecimal getTongTienSauGiam();

    String getTenNguoiNhan();

    String getSoDienThoaiNguoiNhan();

    LocalDateTime getNgayThanhToan();

    Integer getTrangThai();

    String getOrderStatusCode();
}
