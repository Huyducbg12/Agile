package udpm.hn.banmaytinh.core.admin.discounts.discount.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.response.AdDiscountResponse;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.DotGiamGiaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AdDiscountSearchRepository extends DotGiamGiaRepository {

    @Query("""
            SELECT
                d.id AS id,
                d.tenDotGiamGia AS discountName,
                d.maDotGiamGia AS discountCode,
                d.createdDate AS createdDate,
                d.ngayBatDau AS startTime,
                d.ngayKetThuc AS endTime,
                d.phanTramGiamGia AS percentage,
                d.ghiChu AS description,
                d.status AS status,
                (SELECT COUNT(ct.id) FROM DotGiamGiaChiTietSanPham ct WHERE ct.dotGiamGia.id = d.id) AS productCount,
                CASE
                    WHEN (SELECT COUNT(ct.id) FROM DotGiamGiaChiTietSanPham ct WHERE ct.dotGiamGia.id = d.id) > 0
                     AND (SELECT COUNT(ct.id) FROM DotGiamGiaChiTietSanPham ct WHERE ct.dotGiamGia.id = d.id)
                         >= (SELECT COUNT(spct.id) FROM SanPhamChiTiet spct WHERE spct.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE)
                    THEN 'ALL_SYSTEM'
                    ELSE 'PRODUCT'
                END AS scope
            FROM DotGiamGia d
            WHERE (:discountName IS NULL OR d.tenDotGiamGia LIKE CONCAT('%', :discountName, '%'))
              AND (:status IS NULL OR d.status = :status)
              AND (:startDate IS NULL OR d.ngayBatDau >= :startDate)
              AND (:endDate IS NULL OR d.ngayKetThuc <= :endDate)
            ORDER BY d.ngayBatDau DESC
            """)
    List<AdDiscountResponse> filterDiscounts(
            @Param("discountName") String discountName,
            @Param("status") EntityStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
