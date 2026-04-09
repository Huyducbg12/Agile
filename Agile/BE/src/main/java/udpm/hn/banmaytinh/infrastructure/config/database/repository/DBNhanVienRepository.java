package udpm.hn.banmaytinh.infrastructure.config.database.repository;

import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.NhanVien;
import udpm.hn.banmaytinh.repository.NhanVienRepository;

import java.util.Optional;

@Repository
public interface DBNhanVienRepository extends NhanVienRepository {

    Optional<NhanVien> findByEmail(String email);
}
