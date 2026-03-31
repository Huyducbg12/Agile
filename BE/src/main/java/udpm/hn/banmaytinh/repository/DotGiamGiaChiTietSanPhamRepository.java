package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.DotGiamGiaChiTietSanPham;

import java.util.Optional;

@Repository
public interface DotGiamGiaChiTietSanPhamRepository extends JpaRepository<DotGiamGiaChiTietSanPham, String> {

    Optional<DotGiamGiaChiTietSanPham> findByMaDotGiamGiaChiTiet(String maDotGiamGiaChiTiet);
}
