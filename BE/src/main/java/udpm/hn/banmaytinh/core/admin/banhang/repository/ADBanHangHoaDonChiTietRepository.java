package udpm.hn.banmaytinh.core.admin.banhang.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.banhang.model.response.ADBanHangCartItemResponse;
import udpm.hn.banmaytinh.entity.HoaDonChiTiet;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.HoaDonChiTietRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ADBanHangHoaDonChiTietRepository extends HoaDonChiTietRepository {

    Optional<HoaDonChiTiet> findByHoaDon_IdAndSanPhamChiTiet_IdAndStatus(String hoaDonId, String sanPhamChiTietId, EntityStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select hdct
            from HoaDonChiTiet hdct
            join fetch hdct.hoaDon hd
            join fetch hdct.sanPhamChiTiet spct
            where hdct.id = :itemId
            """)
    Optional<HoaDonChiTiet> findByIdForUpdate(@Param("itemId") String itemId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select hdct
            from HoaDonChiTiet hdct
            join fetch hdct.hoaDon hd
            join fetch hdct.sanPhamChiTiet spct
            where hd.id = :hoaDonId
              and spct.id = :sanPhamChiTietId
              and hdct.status = :status
            """)
    Optional<HoaDonChiTiet> findByHoaDonAndSanPhamChiTietForUpdate(
            @Param("hoaDonId") String hoaDonId,
            @Param("sanPhamChiTietId") String sanPhamChiTietId,
            @Param("status") EntityStatus status
    );

    List<HoaDonChiTiet> findAllByHoaDon_IdAndStatus(String hoaDonId, EntityStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select hdct
            from HoaDonChiTiet hdct
            join fetch hdct.hoaDon hd
            join fetch hdct.sanPhamChiTiet spct
            where hd.id = :hoaDonId
              and hdct.status = :status
            order by hdct.createdDate asc
            """)
    List<HoaDonChiTiet> findAllByHoaDonIdAndStatusForUpdate(
            @Param("hoaDonId") String hoaDonId,
            @Param("status") EntityStatus status
    );

    @Query(value = """
            SELECT
                hdct.id AS id,
                hdct.ma_hoa_don_chi_tiet AS maHoaDonChiTiet,
                spct.id AS sanPhamChiTietId,
                spct.ma AS maSanPhamChiTiet,
                sp.ten_san_pham AS tenSanPham,
                th.ten_thuong_hieu AS tenThuongHieu,
                ms.ten_mau_sac AS tenMauSac,
                r.ten_ram AS tenRam,
                oc.ten_o_cung AS tenOCung,
                cpu.ten_cpu AS tenCpu,
                asp.duong_dan_anh AS duongDanAnh,
                hdct.so_luong AS soLuong,
                spct.so_luong AS soLuongTon,
                hdct.gia AS gia,
                hdct.tong_tien AS tongTien
            FROM hoa_don_chi_tiet hdct
            JOIN san_pham_chi_tiet spct ON spct.id = hdct.id_san_pham_chi_tiet
            JOIN san_pham sp ON sp.id = spct.id_san_pham
            LEFT JOIN thuong_hieu th ON th.id = sp.id_thuong_hieu
            LEFT JOIN mau_sac ms ON ms.id = spct.id_mau_sac
            LEFT JOIN ram r ON r.id = spct.id_ram
            LEFT JOIN o_cung oc ON oc.id = spct.id_o_cung
            LEFT JOIN cpu cpu ON cpu.id = spct.id_cpu
            LEFT JOIN anh_san_pham asp ON asp.id = spct.id_anh_san_pham
            WHERE hdct.id_hoa_don = :hoaDonId
              AND hdct.trang_thai = 1
            ORDER BY hdct.created_date ASC
            """, nativeQuery = true)
    List<ADBanHangCartItemResponse> getCartItems(@Param("hoaDonId") String hoaDonId);

    @Query("SELECT hdct.maHoaDonChiTiet FROM HoaDonChiTiet hdct WHERE hdct.maHoaDonChiTiet LIKE :pattern")
    List<String> findDetailCodesByPattern(@Param("pattern") String pattern);
}
