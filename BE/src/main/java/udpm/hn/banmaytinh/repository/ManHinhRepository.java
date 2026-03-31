package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.ManHinh;

import java.util.Optional;

@Repository
public interface ManHinhRepository extends JpaRepository<ManHinh, String> {

    Optional<ManHinh> findByMaManHinh(String maManHinh);
}
