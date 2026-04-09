package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.GioHang;

import java.util.Optional;

@Repository
public interface GioHangRepository extends JpaRepository<GioHang, String> {

    Optional<GioHang> findByMaGioHang(String maGioHang);
}
