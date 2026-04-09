package udpm.hn.banmaytinh.core.admin.banhang.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.banhang.model.response.ADBanHangProductResponse;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.repository.SanPhamChiTietRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface ADBanHangProductRepository extends SanPhamChiTietRepository {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select spct
            from SanPhamChiTiet spct
            join fetch spct.sanPham sp
            left join fetch spct.imei
            where spct.id = :id
            """)
    java.util.Optional<SanPhamChiTiet> findByIdForUpdate(@Param("id") String id);

    @Query(value = """
            SELECT
                spct.id AS id,
                spct.ma AS ma,
                sp.ma AS maSanPham,
                sp.ten_san_pham AS tenSanPham,
                th.ten_thuong_hieu AS tenThuongHieu,
                ms.ten_mau_sac AS tenMauSac,
                r.ten_ram AS tenRam,
                oc.ten_o_cung AS tenOCung,
                cpu.ten_cpu AS tenCpu,
                asp.duong_dan_anh AS duongDanAnh,
                spct.gia_ban AS giaBan,
                COALESCE((
                    SELECT MIN(dggct.gia_sau_khi_giam)
                    FROM dot_giam_gia_chi_tiet_san_pham dggct
                    JOIN dot_giam_gia dgg ON dgg.id = dggct.id_dot_giam_gia
                    WHERE dggct.id_san_pham_chi_tiet = spct.id
                      AND dggct.trang_thai = 1
                      AND dgg.trang_thai = 1
                      AND dgg.ngay_bat_dau <= CURRENT_TIMESTAMP
                      AND dgg.ngay_ket_thuc >= CURRENT_TIMESTAMP
                ), spct.gia_ban) AS giaHienTai,
                spct.so_luong AS soLuong
            FROM san_pham_chi_tiet spct
            JOIN san_pham sp ON sp.id = spct.id_san_pham
            LEFT JOIN thuong_hieu th ON th.id = sp.id_thuong_hieu
            LEFT JOIN mau_sac ms ON ms.id = spct.id_mau_sac
            LEFT JOIN ram r ON r.id = spct.id_ram
            LEFT JOIN o_cung oc ON oc.id = spct.id_o_cung
            LEFT JOIN cpu cpu ON cpu.id = spct.id_cpu
            LEFT JOIN anh_san_pham asp ON asp.id = spct.id_anh_san_pham
            WHERE spct.trang_thai = 1
              AND sp.trang_thai = 1
              AND (:keyword IS NULL OR :keyword = '' OR
                   sp.ten_san_pham LIKE CONCAT('%', :keyword, '%') OR
                   spct.ma LIKE CONCAT('%', :keyword, '%') OR
                   sp.ma LIKE CONCAT('%', :keyword, '%') OR
                   th.ten_thuong_hieu LIKE CONCAT('%', :keyword, '%'))
              AND (:onlyAvailable IS NULL OR :onlyAvailable = FALSE OR COALESCE(spct.so_luong, 0) > 0)
            ORDER BY spct.created_date DESC
            """,
            countQuery = """
            SELECT COUNT(1)
            FROM san_pham_chi_tiet spct
            JOIN san_pham sp ON sp.id = spct.id_san_pham
            LEFT JOIN thuong_hieu th ON th.id = sp.id_thuong_hieu
            WHERE spct.trang_thai = 1
              AND sp.trang_thai = 1
              AND (:keyword IS NULL OR :keyword = '' OR
                   sp.ten_san_pham LIKE CONCAT('%', :keyword, '%') OR
                   spct.ma LIKE CONCAT('%', :keyword, '%') OR
                   sp.ma LIKE CONCAT('%', :keyword, '%') OR
                   th.ten_thuong_hieu LIKE CONCAT('%', :keyword, '%'))
              AND (:onlyAvailable IS NULL OR :onlyAvailable = FALSE OR COALESCE(spct.so_luong, 0) > 0)
            """,
            nativeQuery = true)
    Page<ADBanHangProductResponse> getProducts(
            @Param("keyword") String keyword,
            @Param("onlyAvailable") Boolean onlyAvailable,
            Pageable pageable
    );

    @Query("""
            select min(ct.giaSauKhiGiam)
            from DotGiamGiaChiTietSanPham ct
            join ct.dotGiamGia dg
            where ct.sanPhamChiTiet.id = :productDetailId
              and ct.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE
              and dg.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE
              and dg.ngayBatDau <= :now
              and dg.ngayKetThuc >= :now
            """)
    BigDecimal findCurrentPromotionPrice(
            @Param("productDetailId") String productDetailId,
            @Param("now") LocalDateTime now
    );
}
