package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.DiaChi;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.util.Optional;
import java.util.List;

@Repository
public interface DiaChiRepository extends JpaRepository<DiaChi, String> {

    Optional<DiaChi> findFirstByNhanVien_IdAndStatus(String nhanVienId, EntityStatus status);

    List<DiaChi> findAllByNhanVien_IdAndStatus(String nhanVienId, EntityStatus status);
}
