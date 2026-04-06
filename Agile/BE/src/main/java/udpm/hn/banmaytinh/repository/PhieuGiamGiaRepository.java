package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PhieuGiamGiaRepository extends JpaRepository<PhieuGiamGia, String> {

    Optional<PhieuGiamGia> findByMaPhieuGiamGia(String maPhieuGiamGia);

    long countByStatusAndNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqual(
            EntityStatus status,
            LocalDateTime nowStart,
            LocalDateTime nowEnd
    );
}
