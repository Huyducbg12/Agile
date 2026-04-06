package udpm.hn.banmaytinh.core.admin.banhang.model.response;

import java.math.BigDecimal;

public interface ADBanHangProductResponse {

    String getId();

    String getMa();

    String getMaSanPham();

    String getTenSanPham();

    String getTenThuongHieu();

    String getTenMauSac();

    String getTenRam();

    String getTenOCung();

    String getTenCpu();

    String getDuongDanAnh();

    BigDecimal getGiaBan();

    BigDecimal getGiaHienTai();

    Integer getSoLuong();
}
