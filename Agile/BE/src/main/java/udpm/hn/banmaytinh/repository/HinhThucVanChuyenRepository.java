package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.HinhThucVanChuyen;

import java.util.Optional;

@Repository
public interface HinhThucVanChuyenRepository extends JpaRepository<HinhThucVanChuyen, String> {

    Optional<HinhThucVanChuyen> findByMaHinhThucVanChuyen(String maHinhThucVanChuyen);
}
