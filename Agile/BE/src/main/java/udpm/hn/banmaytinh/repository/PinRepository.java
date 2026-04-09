package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.Pin;

import java.util.Optional;

@Repository
public interface PinRepository extends JpaRepository<Pin, String> {

    Optional<Pin> findByMaPin(String maPin);
}
