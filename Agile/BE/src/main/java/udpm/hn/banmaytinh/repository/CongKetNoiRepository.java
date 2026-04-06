package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.CongKetNoi;

import java.util.Optional;

@Repository
public interface CongKetNoiRepository extends JpaRepository<CongKetNoi, String> {

    Optional<CongKetNoi> findByMaCongKetNoi(String maCongKetNoi);
}
