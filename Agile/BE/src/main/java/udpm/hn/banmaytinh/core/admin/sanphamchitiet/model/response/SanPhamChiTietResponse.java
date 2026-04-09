package udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.response;

import java.math.BigDecimal;

public interface SanPhamChiTietResponse {

    String getId();

    Integer getOrderNumber();

    String getMa();

    String getSanPhamId();

    String getTenSanPham();

    String getMaSanPham();

    String getImeiId();

    String getImei();

    String getMauSacId();

    String getTenMauSac();

    String getRamId();

    String getTenRam();

    String getOCungId();

    String getTenOCung();

    String getChatLieuId();

    String getMaChatLieu();

    String getGpuId();

    String getTenGpu();

    String getCpuId();

    String getTenCpu();

    String getAnhSanPhamId();

    String getMaAnhSanPham();

    Integer getThuTuAnhSanPham();

    String getDuongDanAnh();

    BigDecimal getGiaBan();

    Integer getSoLuong();

    Integer getStatus();

    Long getCreatedDate();
}
