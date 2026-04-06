package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.ChiTietGioHang;

import java.util.Optional;

@Repository
public interface ChiTietGioHangRepository extends JpaRepository<ChiTietGioHang, String> {

    Optional<ChiTietGioHang> findByMaChiTietGioHang(String maChiTietGioHang);
}
