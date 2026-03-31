package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.Cpu;

import java.util.Optional;

@Repository
public interface CpuRepository extends JpaRepository<Cpu, String> {

    Optional<Cpu> findByMaCpu(String maCpu);
}
