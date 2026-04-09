package udpm.hn.banmaytinh.core.admin.discounts.discount.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.response.AdDiscountResponse;
import udpm.hn.banmaytinh.entity.DotGiamGia;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.DotGiamGiaRepository;

import java.util.List;
import java.util.Optional;

public interface AdDiscountRepossitory extends DotGiamGiaRepository {

    @Query(
            value = """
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
                        (SELECT COUNT(ct.id) FROM DotGiamGiaChiTietSanPham ct
                            WHERE ct.dotGiamGia.id = d.id AND ct.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE) AS productCount,
                        CASE
                            WHEN (SELECT COUNT(ct.id) FROM DotGiamGiaChiTietSanPham ct
                                  WHERE ct.dotGiamGia.id = d.id AND ct.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE) > 0
                             AND (SELECT COUNT(ct.id) FROM DotGiamGiaChiTietSanPham ct
                                  WHERE ct.dotGiamGia.id = d.id AND ct.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE)
                                 >= (SELECT COUNT(spct.id) FROM SanPhamChiTiet spct
                                     WHERE spct.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE)
                            THEN 'ALL_SYSTEM'
                            ELSE 'PRODUCT'
                        END AS scope
                    FROM DotGiamGia d
                    WHERE (:discountName IS NULL OR d.tenDotGiamGia LIKE CONCAT('%', :discountName, '%'))
                      AND (:status IS NULL OR d.status = :status)
                    ORDER BY d.ngayBatDau DESC
                    """,
            countQuery = """
                    SELECT COUNT(d.id)
                    FROM DotGiamGia d
                    WHERE (:discountName IS NULL OR d.tenDotGiamGia LIKE CONCAT('%', :discountName, '%'))
                      AND (:status IS NULL OR d.status = :status)
                    """
    )
    Page<AdDiscountResponse> getAllDiscount(
            Pageable pageable,
            @Param("discountName") String discountName,
            @Param("status") EntityStatus status
    );

    Optional<DotGiamGia> findByTenDotGiamGia(String tenDotGiamGia);

    List<DotGiamGia> findAllByTenDotGiamGiaAndIdNot(String tenDotGiamGia, String id);

    List<DotGiamGia> findAllByMaDotGiamGiaAndIdNot(String maDotGiamGia, String id);

    @Query("SELECT d.maDotGiamGia FROM DotGiamGia d WHERE d.maDotGiamGia LIKE :pattern")
    List<String> findDiscountCodesByPattern(@Param("pattern") String pattern);
}
