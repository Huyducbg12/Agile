package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.SanPham;

import java.util.Optional;

@Repository
public interface SanPhamRepository extends JpaRepository<SanPham, String> {

    Optional<SanPham> findByMa(String ma);
}
