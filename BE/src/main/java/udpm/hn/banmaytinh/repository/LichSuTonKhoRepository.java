package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.LichSuTonKho;

@Repository
public interface LichSuTonKhoRepository extends JpaRepository<LichSuTonKho, String> {
}
