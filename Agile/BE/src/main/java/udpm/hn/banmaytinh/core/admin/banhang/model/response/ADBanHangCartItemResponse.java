package udpm.hn.banmaytinh.core.admin.banhang.model.response;

import java.math.BigDecimal;

public interface ADBanHangCartItemResponse {

    String getId();

    String getMaHoaDonChiTiet();

    String getSanPhamChiTietId();

    String getMaSanPhamChiTiet();

    String getTenSanPham();

    String getTenThuongHieu();

    String getTenMauSac();

    String getTenRam();

    String getTenOCung();

    String getTenCpu();

    String getDuongDanAnh();

    Integer getSoLuong();

    Integer getSoLuongTon();

    BigDecimal getGia();

    BigDecimal getTongTien();
}
