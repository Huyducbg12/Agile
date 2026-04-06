package udpm.hn.banmaytinh.core.admin.banhang.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.banhang.model.response.ADBanHangInvoiceResponse;
import udpm.hn.banmaytinh.entity.HoaDon;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.HoaDonRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ADBanHangRepository extends HoaDonRepository {

    @Query(value = """
            SELECT
                hd.id AS id,
                hd.ma_hoa_don AS maHoaDon,
                hd.loai_don AS loaiDon,
                nv.ma_nhan_vien AS maNhanVien,
                nv.ten_nhan_vien AS tenNhanVien,
                kh.ma_khach_hang AS maKhachHang,
                kh.ten_khach_hang AS tenKhachHang,
                hd.tong_tien AS tongTien,
                hd.tong_tien_sau_giam AS tongTienSauGiam,
                hd.phi_van_chuyen AS phiVanChuyen,
                CASE
                    WHEN hd.trang_thai = 0 THEN 'CANCELLED'
                    WHEN hd.ngay_thanh_toan IS NULL THEN 'DRAFT'
                    ELSE 'PAID'
                END AS orderStatus,
                hd.created_date AS createdDate
            FROM hoa_don hd
            LEFT JOIN nhan_vien nv ON nv.id = hd.id_nhan_vien
            LEFT JOIN khach_hang kh ON kh.id = hd.id_khach_hang
            WHERE hd.trang_thai = 1
              AND hd.ngay_thanh_toan IS NULL
            ORDER BY hd.created_date DESC
            """, nativeQuery = true)
    List<ADBanHangInvoiceResponse> getDraftInvoices();

    @Query("""
            select hd
            from HoaDon hd
            left join fetch hd.nhanVien
            left join fetch hd.khachHang
            left join fetch hd.phieuGiamGia
            left join fetch hd.hinhThucVanChuyen
            where hd.id = :id
            """)
    Optional<HoaDon> findDetailById(@Param("id") String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select hd
            from HoaDon hd
            left join fetch hd.nhanVien
            left join fetch hd.khachHang
            left join fetch hd.phieuGiamGia
            left join fetch hd.hinhThucVanChuyen
            where hd.id = :id
            """)
    Optional<HoaDon> findDetailByIdForUpdate(@Param("id") String id);

    @Query("SELECT hd.maHoaDon FROM HoaDon hd WHERE hd.maHoaDon LIKE :pattern")
    List<String> findInvoiceCodesByPattern(@Param("pattern") String pattern);

    long countByStatusAndNgayThanhToanIsNull(EntityStatus status);
}
