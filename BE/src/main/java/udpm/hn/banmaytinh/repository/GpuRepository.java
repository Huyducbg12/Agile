package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.Gpu;

import java.util.Optional;

@Repository
public interface GpuRepository extends JpaRepository<Gpu, String> {

    Optional<Gpu> findByMaGpu(String maGpu);
}
