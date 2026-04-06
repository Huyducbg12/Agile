package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.HeDieuHanh;

import java.util.Optional;

@Repository
public interface HeDieuHanhRepository extends JpaRepository<HeDieuHanh, String> {

    Optional<HeDieuHanh> findByMaHeDieuHanh(String maHeDieuHanh);
}
