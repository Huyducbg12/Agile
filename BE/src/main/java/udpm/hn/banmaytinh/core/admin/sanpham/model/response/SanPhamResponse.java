package udpm.hn.banmaytinh.core.admin.sanpham.model.response;

public interface SanPhamResponse {

    String getId();

    Integer getOrderNumber();

    String getMa();

    String getTenSanPham();

    String getManHinhId();

    String getTenManHinh();

    String getThuongHieuId();

    String getTenThuongHieu();

    String getPinId();

    String getTenPin();

    String getCongKetNoiId();

    String getTenCongKetNoi();

    String getHeDieuHanhId();

    String getTenHeDieuHanh();

    Integer getStatus();

    Long getCreatedDate();

    Integer getVariantCount();

    Integer getTotalQuantity();
}
