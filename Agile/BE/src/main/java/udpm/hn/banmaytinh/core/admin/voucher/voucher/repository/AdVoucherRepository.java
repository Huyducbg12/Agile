package udpm.hn.banmaytinh.core.admin.voucher.voucher.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.model.response.AdCustomerResponse;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.model.response.AdVoucherResponse;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.PhieuGiamGiaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AdVoucherRepository extends PhieuGiamGiaRepository {

    @Query(
            value = """
                    SELECT
                        p.id AS id,
                        p.maPhieuGiamGia AS code,
                        p.tenPhieu AS name,
                        p.loaiPhieu AS typeVoucher,
                        CASE WHEN p.phanTramGiamGia IS NOT NULL THEN p.phanTramGiamGia ELSE p.soTienGiam END AS discountValue,
                        p.giamToiDa AS maxValue,
                        CASE WHEN (SELECT COUNT(ct.id) FROM PhieuGiamGiaChiTiet ct WHERE ct.phieuGiamGia.id = p.id) > 0
                             THEN 'INDIVIDUAL' ELSE 'ALL_CUSTOMERS' END AS targetType,
                        (SELECT COUNT(ct.id) FROM PhieuGiamGiaChiTiet ct WHERE ct.phieuGiamGia.id = p.id) AS assignedCustomerCount,
                        (SELECT COUNT(ct.id) FROM PhieuGiamGiaChiTiet ct
                            WHERE ct.phieuGiamGia.id = p.id AND COALESCE(ct.soLuotSuDung, 0) > 0) AS usedCustomerCount,
                        p.ngayBatDau AS startDate,
                        p.ngayKetThuc AS endDate,
                        p.ghiChu AS note,
                        p.status AS status,
                        p.createdDate AS createdDate
                    FROM PhieuGiamGia p
                    WHERE (:q IS NULL OR p.tenPhieu LIKE CONCAT('%', :q, '%') OR p.maPhieuGiamGia LIKE CONCAT('%', :q, '%'))
                      AND (:startDate IS NULL OR p.ngayBatDau >= :startDate)
                      AND (:endDate IS NULL OR p.ngayKetThuc <= :endDate)
                      AND (:typeVoucher IS NULL OR p.loaiPhieu = :typeVoucher)
                      AND (:status IS NULL OR p.status = :status)
                      AND (:targetType IS NULL
                           OR (:targetType = 'ALL_CUSTOMERS' AND NOT EXISTS (
                                    SELECT 1 FROM PhieuGiamGiaChiTiet ct WHERE ct.phieuGiamGia.id = p.id
                               ))
                           OR (:targetType = 'INDIVIDUAL' AND EXISTS (
                                    SELECT 1 FROM PhieuGiamGiaChiTiet ct WHERE ct.phieuGiamGia.id = p.id
                               )))
                      AND (:period IS NULL
                           OR (:period = 'UPCOMING' AND p.ngayBatDau > :now)
                           OR (:period = 'ENDED' AND p.ngayKetThuc < :now)
                           OR (:period = 'ONGOING' AND p.ngayBatDau <= :now AND p.ngayKetThuc >= :now AND p.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE)
                           OR (:period = 'PAUSED' AND p.ngayBatDau <= :now AND p.ngayKetThuc >= :now AND p.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.INACTIVE))
                    ORDER BY p.createdDate DESC
                    """,
            countQuery = """
                    SELECT COUNT(p.id)
                    FROM PhieuGiamGia p
                    WHERE (:q IS NULL OR p.tenPhieu LIKE CONCAT('%', :q, '%') OR p.maPhieuGiamGia LIKE CONCAT('%', :q, '%'))
                      AND (:startDate IS NULL OR p.ngayBatDau >= :startDate)
                      AND (:endDate IS NULL OR p.ngayKetThuc <= :endDate)
                      AND (:typeVoucher IS NULL OR p.loaiPhieu = :typeVoucher)
                      AND (:status IS NULL OR p.status = :status)
                      AND (:targetType IS NULL
                           OR (:targetType = 'ALL_CUSTOMERS' AND NOT EXISTS (
                                    SELECT 1 FROM PhieuGiamGiaChiTiet ct WHERE ct.phieuGiamGia.id = p.id
                               ))
                           OR (:targetType = 'INDIVIDUAL' AND EXISTS (
                                    SELECT 1 FROM PhieuGiamGiaChiTiet ct WHERE ct.phieuGiamGia.id = p.id
                               )))
                      AND (:period IS NULL
                           OR (:period = 'UPCOMING' AND p.ngayBatDau > :now)
                           OR (:period = 'ENDED' AND p.ngayKetThuc < :now)
                           OR (:period = 'ONGOING' AND p.ngayBatDau <= :now AND p.ngayKetThuc >= :now AND p.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.ACTIVE)
                           OR (:period = 'PAUSED' AND p.ngayBatDau <= :now AND p.ngayKetThuc >= :now AND p.status = udpm.hn.banmaytinh.infrastructure.constant.EntityStatus.INACTIVE))
                    """
    )
    Page<AdVoucherResponse> getVouchers(
            Pageable pageable,
            @Param("q") String q,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("typeVoucher") String typeVoucher,
            @Param("status") EntityStatus status,
            @Param("targetType") String targetType,
            @Param("period") String period,
            @Param("now") LocalDateTime now
    );

    @Query("""
            SELECT
                p.id AS id,
                p.maPhieuGiamGia AS code,
                p.tenPhieu AS name,
                p.loaiPhieu AS typeVoucher,
                CASE WHEN p.phanTramGiamGia IS NOT NULL THEN p.phanTramGiamGia ELSE p.soTienGiam END AS discountValue,
                p.giamToiDa AS maxValue,
                CASE WHEN (SELECT COUNT(ct.id) FROM PhieuGiamGiaChiTiet ct WHERE ct.phieuGiamGia.id = p.id) > 0
                     THEN 'INDIVIDUAL' ELSE 'ALL_CUSTOMERS' END AS targetType,
                (SELECT COUNT(ct.id) FROM PhieuGiamGiaChiTiet ct WHERE ct.phieuGiamGia.id = p.id) AS assignedCustomerCount,
                (SELECT COUNT(ct.id) FROM PhieuGiamGiaChiTiet ct
                    WHERE ct.phieuGiamGia.id = p.id AND COALESCE(ct.soLuotSuDung, 0) > 0) AS usedCustomerCount,
                p.ngayBatDau AS startDate,
                p.ngayKetThuc AS endDate,
                p.ghiChu AS note,
                p.status AS status,
                p.createdDate AS createdDate
            FROM PhieuGiamGia p
            WHERE p.id = :id
            """)
    Optional<AdVoucherResponse> getVoucherById(@Param("id") String id);

    Optional<PhieuGiamGia> findByTenPhieu(String tenPhieu);

    @Query("""
            SELECT
                kh.id AS id,
                kh.maKhachHang AS customerCode,
                kh.tenKhachHang AS customerName,
                kh.sdt AS customerPhone,
                kh.email AS customerEmail,
                kh.status AS customerStatus
            FROM PhieuGiamGiaChiTiet ct
            JOIN ct.khachHang kh
            WHERE ct.phieuGiamGia.id = :voucherId
            """)
    Page<AdCustomerResponse> findAssignedCustomersByVoucherId(@Param("voucherId") String voucherId, Pageable pageable);

    @Query("""
            SELECT
                kh.id AS id,
                kh.maKhachHang AS customerCode,
                kh.tenKhachHang AS customerName,
                kh.sdt AS customerPhone,
                kh.email AS customerEmail,
                kh.status AS customerStatus
            FROM PhieuGiamGiaChiTiet ct
            JOIN ct.khachHang kh
            WHERE ct.phieuGiamGia.maPhieuGiamGia = :code
              AND COALESCE(ct.soLuotSuDung, 0) > 0
            """)
    Page<AdCustomerResponse> findUsedCustomersByVoucherCode(@Param("code") String code, Pageable pageable);

    @Query("SELECT p.maPhieuGiamGia FROM PhieuGiamGia p WHERE p.maPhieuGiamGia LIKE :pattern")
    List<String> findVoucherCodesByPattern(@Param("pattern") String pattern);
}
