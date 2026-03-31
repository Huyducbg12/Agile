package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdProductDetailResponse;
import udpm.hn.banmaytinh.repository.SanPhamChiTietRepository;

import java.util.List;

public interface AdProductDetailRepository extends SanPhamChiTietRepository {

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
            WHERE spct.sanPham.id = :productId
            ORDER BY spct.createdDate DESC
            """)
    List<AdProductDetailResponse> findProductDetailsByProductId(@Param("productId") String productId);

    @Query("SELECT spct.id FROM SanPhamChiTiet spct WHERE spct.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE")
    List<String> findAllActiveProductDetailIds();
}
