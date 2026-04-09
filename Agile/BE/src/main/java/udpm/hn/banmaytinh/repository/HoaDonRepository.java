package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.HoaDon;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, String> {

    Optional<HoaDon> findByMaHoaDon(String maHoaDon);

    List<HoaDon> findAllByStatusAndNgayThanhToanBetween(EntityStatus status, LocalDateTime start, LocalDateTime end);

    @Query("""
            select hd
            from HoaDon hd
            left join fetch hd.khachHang kh
            left join fetch hd.nhanVien nv
            where hd.status = :status
              and hd.ngayThanhToan between :start and :end
            """)
    List<HoaDon> findDashboardInvoices(
            @Param("status") EntityStatus status,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
