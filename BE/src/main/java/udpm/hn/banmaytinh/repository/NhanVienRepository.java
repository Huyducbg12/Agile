package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.NhanVien;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.util.Optional;

@Repository
public interface NhanVienRepository extends JpaRepository<NhanVien, String> {

    Optional<NhanVien> findByMaNhanVien(String maNhanVien);

    long countByStatus(EntityStatus status);

    Optional<NhanVien> findByTaiKhoan_Id(String taiKhoanId);

    Optional<NhanVien> findByEmail(String email);
}
