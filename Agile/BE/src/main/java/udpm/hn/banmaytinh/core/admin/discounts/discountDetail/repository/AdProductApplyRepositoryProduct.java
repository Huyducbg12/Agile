package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdDiscountDetailRespone;
import udpm.hn.banmaytinh.repository.DotGiamGiaChiTietSanPhamRepository;

public interface AdProductApplyRepositoryProduct extends DotGiamGiaChiTietSanPhamRepository {

    @Query("""
            SELECT
                ct.id AS id,
                ct.dotGiamGia.id AS discountId,
                ct.dotGiamGia.maDotGiamGia AS discountCode,
                ct.sanPhamChiTiet.id AS productDetailId,
                ct.sanPhamChiTiet.ma AS productDetailCode,
                ct.sanPhamChiTiet.sanPham.tenSanPham AS productName,
                ct.giaTruocKhiGiam AS originalPrice,
                ct.giaSauKhiGiam AS salePrice,
                ct.ghiChu AS description,
                ct.status AS status
            FROM DotGiamGiaChiTietSanPham ct
            WHERE ct.dotGiamGia.id = :discountId
            ORDER BY ct.createdDate DESC
            """)
    Page<AdDiscountDetailRespone> getAllAppliedProductsByDiscount(@Param("discountId") String discountId, Pageable pageable);
}
