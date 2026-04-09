package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.HoaDonChiTiet;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HoaDonChiTietRepository extends JpaRepository<HoaDonChiTiet, String> {

    Optional<HoaDonChiTiet> findByMaHoaDonChiTiet(String maHoaDonChiTiet);

    @Query("""
            select hdct
            from HoaDonChiTiet hdct
            join fetch hdct.hoaDon hd
            join fetch hdct.sanPhamChiTiet spct
            join fetch spct.sanPham sp
            left join fetch spct.anhSanPham asp
            where hd.status = :status
              and hdct.status = :status
              and hd.ngayThanhToan between :start and :end
            """)
    List<HoaDonChiTiet> findDashboardDetails(
            @Param("status") EntityStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
