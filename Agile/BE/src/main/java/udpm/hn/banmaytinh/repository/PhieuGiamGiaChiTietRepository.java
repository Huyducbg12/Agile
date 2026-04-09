package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.PhieuGiamGiaChiTiet;

import java.util.Optional;

@Repository
public interface PhieuGiamGiaChiTietRepository extends JpaRepository<PhieuGiamGiaChiTiet, String> {

    Optional<PhieuGiamGiaChiTiet> findByMaPhieuGiamGiaChiTiet(String maPhieuGiamGiaChiTiet);
}
