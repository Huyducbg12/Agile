package udpm.hn.banmaytinh.core.admin.hoadon.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.hoadon.model.response.ADHoaDonChiTietResponse;
import udpm.hn.banmaytinh.repository.HoaDonChiTietRepository;

@Repository
public interface ADHoaDonChiTietRepository extends HoaDonChiTietRepository {

    @Query(value = """
            SELECT
                hdct.id AS id,
                hdct.ma_hoa_don_chi_tiet AS maHoaDonChiTiet,
                spct.ma AS maSanPhamChiTiet,
                sp.ten_san_pham AS tenSanPham,
                ids.imei AS imei,
                hdct.so_luong AS soLuong,
                hdct.gia AS gia,
                hdct.tong_tien AS tongTien,
                hdct.trang_thai AS trangThai
            FROM hoa_don_chi_tiet hdct
            LEFT JOIN san_pham_chi_tiet spct ON spct.id = hdct.id_san_pham_chi_tiet
            LEFT JOIN san_pham sp ON sp.id = spct.id_san_pham
            LEFT JOIN imei_da_ban ids ON ids.id = hdct.id_imei_da_ban
            WHERE (:idHoaDon IS NULL OR hdct.id_hoa_don = :idHoaDon)
            ORDER BY hdct.created_date DESC
            """,
            countQuery = """
            SELECT COUNT(1)
            FROM hoa_don_chi_tiet hdct
            WHERE (:idHoaDon IS NULL OR hdct.id_hoa_don = :idHoaDon)
            """,
            nativeQuery = true)
    Page<ADHoaDonChiTietResponse> getHoaDonChiTiet(@Param("idHoaDon") String idHoaDon, Pageable pageable);
}
