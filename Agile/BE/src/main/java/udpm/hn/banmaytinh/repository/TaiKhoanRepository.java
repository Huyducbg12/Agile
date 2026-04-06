package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.TaiKhoan;

import java.util.Optional;

@Repository
public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, String> {

    Optional<TaiKhoan> findByMaTaiKhoan(String maTaiKhoan);

    Optional<TaiKhoan> findByTenTaiKhoan(String tenTaiKhoan);

    Optional<TaiKhoan> findByTenTaiKhoanIgnoreCase(String tenTaiKhoan);
}
