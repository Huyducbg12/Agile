package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.KhachHang;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface KhachHangRepository extends JpaRepository<KhachHang, String> {

    Optional<KhachHang> findByMaKhachHang(String maKhachHang);

    long countByStatus(EntityStatus status);

    List<KhachHang> findAllByStatus(EntityStatus status);

    Optional<KhachHang> findByTaiKhoan_Id(String taiKhoanId);
}
