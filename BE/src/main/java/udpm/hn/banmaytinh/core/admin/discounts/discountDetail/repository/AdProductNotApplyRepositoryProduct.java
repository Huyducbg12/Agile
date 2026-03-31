package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdProductDetailResponse;
import udpm.hn.banmaytinh.repository.SanPhamChiTietRepository;

public interface AdProductNotApplyRepositoryProduct extends SanPhamChiTietRepository {

    @Query("""
            SELECT
                spct.id AS id,
                spct.sanPham.id AS productId,
                spct.ma AS productDetailCode,
                spct.sanPham.tenSanPham AS productName,
                spct.mauSac.tenMauSac AS colorName,
                spct.ram.tenRam AS ramName,
                spct.oCung.tenOCung AS storageName,
                spct.giaBan AS currentPrice,
                spct.soLuong AS quantity,
                spct.status AS status
            FROM SanPhamChiTiet spct
            WHERE NOT EXISTS (
                SELECT 1 FROM DotGiamGiaChiTietSanPham ct
                WHERE ct.sanPhamChiTiet.id = spct.id
                  AND ct.dotGiamGia.id = :discountId
            )
            ORDER BY spct.createdDate DESC
            """)
    Page<AdProductDetailResponse> getAllNotAppliedProductsByDiscount(@Param("discountId") String discountId, Pageable pageable);
}
