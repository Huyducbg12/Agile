package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.AnhSanPham;

import java.util.Optional;

@Repository
public interface AnhSanPhamRepository extends JpaRepository<AnhSanPham, String> {

    Optional<AnhSanPham> findByMaAnhSanPham(String maAnhSanPham);
}
