package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface SanPhamChiTietRepository extends JpaRepository<SanPhamChiTiet, String> {

    Optional<SanPhamChiTiet> findByMa(String ma);

    List<SanPhamChiTiet> findAllByStatus(EntityStatus status);

    @Query("""
            select spct
            from SanPhamChiTiet spct
            join fetch spct.sanPham sp
            left join fetch spct.anhSanPham asp
            where spct.status = :status
            """)
    List<SanPhamChiTiet> findDashboardProducts(@Param("status") EntityStatus status);
    //
}
