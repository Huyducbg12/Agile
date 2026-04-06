package udpm.hn.banmaytinh.core.admin.banhang.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ADBanHangInvoiceDetailResponse {

    private String id;

    private String maHoaDon;

    private String loaiDon;

    private String orderStatus;

    private String nhanVienId;

    private String maNhanVien;

    private String tenNhanVien;

    private String khachHangId;

    private String maKhachHang;

    private String tenKhachHang;

    private String phieuGiamGiaId;

    private String maPhieuGiamGia;

    private String tenPhieuGiamGia;

    private String hinhThucVanChuyenId;

    private String tenHinhThucVanChuyen;

    private BigDecimal tongTienHang;

    private BigDecimal phiVanChuyen;

    private BigDecimal giaTriGiamVoucher;

    private BigDecimal tongTienThanhToan;

    private String tenNguoiNhan;

    private String diaChiNguoiNhan;

    private String soDienThoaiNguoiNhan;

    private String ghiChu;

    private Long createdDate;

    private LocalDateTime ngayThanhToan;

    private Integer soLuongSanPham;

    private List<ADBanHangCartItemResponse> items;
}
