package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdProductRespone;
import udpm.hn.banmaytinh.repository.SanPhamRepository;

public interface AdProductDiscountRepository extends SanPhamRepository {

    @Query("""
            SELECT
                sp.id AS id,
                sp.ma AS productCode,
                sp.tenSanPham AS productName,
                sp.thuongHieu.tenThuongHieu AS brandName,
                sp.status AS status
            FROM SanPham sp
            ORDER BY sp.createdDate DESC
            """)
    Page<AdProductRespone> getAllProducts(Pageable pageable);
}
