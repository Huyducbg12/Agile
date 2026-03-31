package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.OCung;

import java.util.Optional;

@Repository
public interface OCungRepository extends JpaRepository<OCung, String> {

    Optional<OCung> findByMaOCung(String maOCung);
}
