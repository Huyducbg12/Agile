package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.banmaytinh.entity.DotGiamGiaChiTietSanPham;
import udpm.hn.banmaytinh.repository.DotGiamGiaChiTietSanPhamRepository;

import java.util.List;
import java.util.Optional;

public interface CRUDProductDiscountRepository extends DotGiamGiaChiTietSanPhamRepository {

    Optional<DotGiamGiaChiTietSanPham> findByDotGiamGia_IdAndSanPhamChiTiet_Id(String dotGiamGiaId, String sanPhamChiTietId);

    @Query("SELECT ct.maDotGiamGiaChiTiet FROM DotGiamGiaChiTietSanPham ct WHERE ct.maDotGiamGiaChiTiet LIKE :pattern")
    List<String> findDetailCodesByPattern(@Param("pattern") String pattern);
}
