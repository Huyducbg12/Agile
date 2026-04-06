package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.Imei;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImeiRepository extends JpaRepository<Imei, String> {

    Optional<Imei> findByMa(String ma);

    Optional<Imei> findByImei(String imei);

    long countBySanPhamChiTiet_IdAndStatus(String sanPhamChiTietId, EntityStatus status);

    List<Imei> findAllBySanPhamChiTiet_IdAndStatus(String sanPhamChiTietId, EntityStatus status);

    Optional<Imei> findFirstBySanPhamChiTiet_IdAndStatusOrderByCreatedDateAsc(String sanPhamChiTietId, EntityStatus status);
}
