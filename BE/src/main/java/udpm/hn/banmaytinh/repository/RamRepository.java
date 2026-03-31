package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.Ram;

import java.util.Optional;

@Repository
public interface RamRepository extends JpaRepository<Ram, String> {

    Optional<Ram> findByMaRam(String maRam);
}
