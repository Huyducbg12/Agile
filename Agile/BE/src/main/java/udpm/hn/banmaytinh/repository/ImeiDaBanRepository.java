package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.ImeiDaBan;

import java.util.Optional;

@Repository
public interface ImeiDaBanRepository extends JpaRepository<ImeiDaBan, String> {

    Optional<ImeiDaBan> findByMa(String ma);
}
