package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.MauSac;

import java.util.Optional;

@Repository
public interface MauSacRepository extends JpaRepository<MauSac, String> {

    Optional<MauSac> findByMaMauSac(String maMauSac);
}
