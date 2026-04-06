package udpm.hn.banmaytinh.core.admin.phieugiamgia.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.phieugiamgia.model.response.PhieuGiamGiaResponse;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;
import udpm.hn.banmaytinh.repository.PhieuGiamGiaRepository;

import java.util.Optional;

@Repository
public interface ADPhieuGiamGiaRepository extends PhieuGiamGiaRepository {

    @Query(value = """
        SELECT
            ROW_NUMBER() OVER (ORDER BY p.created_date ASC) AS orderNumber,
            p.id AS id,
            p.ma_phieu_giam_gia AS maPhieuGiamGia,
            p.ten_phieu AS tenPhieu,
            p.loai_phieu AS loaiPhieu,
            p.phan_tram_giam_gia AS phanTramGiamGia,
            p.so_tien_giam AS soTienGiam,
            p.giam_toi_da AS giamToiDa,
            p.ngay_bat_dau AS ngayBatDau,
            p.ngay_ket_thuc AS ngayKetThuc,
            p.trang_thai AS status,
            p.created_date AS createdDate
        FROM phieu_giam_gia p
        WHERE
            (:maPhieuGiamGia IS NULL OR p.ma_phieu_giam_gia LIKE CONCAT('%', :maPhieuGiamGia, '%'))
            AND (:tenPhieu IS NULL OR p.ten_phieu LIKE CONCAT('%', :tenPhieu, '%'))
            AND (:loaiPhieu IS NULL OR p.loai_phieu = :loaiPhieu)
            AND (:status IS NULL OR p.trang_thai = :status)
        ORDER BY p.created_date ASC
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM phieu_giam_gia p
        WHERE
            (:maPhieuGiamGia IS NULL OR p.ma_phieu_giam_gia LIKE CONCAT('%', :maPhieuGiamGia, '%'))
            AND (:tenPhieu IS NULL OR p.ten_phieu LIKE CONCAT('%', :tenPhieu, '%'))
            AND (:loaiPhieu IS NULL OR p.loai_phieu = :loaiPhieu)
            AND (:status IS NULL OR p.trang_thai = :status)
        """,
            nativeQuery = true)
    Page<PhieuGiamGiaResponse> findAllPhieuGiamGia(
            @Param("maPhieuGiamGia") String maPhieuGiamGia,
            @Param("tenPhieu") String tenPhieu,
            @Param("loaiPhieu") String loaiPhieu,
            @Param("status") Integer status,
            Pageable pageable
    );

    @Query(value = """
        SELECT
            1 AS orderNumber,
            p.id AS id,
            p.ma_phieu_giam_gia AS maPhieuGiamGia,
            p.ten_phieu AS tenPhieu,
            p.loai_phieu AS loaiPhieu,
            p.phan_tram_giam_gia AS phanTramGiamGia,
            p.so_tien_giam AS soTienGiam,
            p.giam_toi_da AS giamToiDa,
            p.ngay_bat_dau AS ngayBatDau,
            p.ngay_ket_thuc AS ngayKetThuc,
            p.trang_thai AS status,
            p.created_date AS createdDate
        FROM phieu_giam_gia p
        WHERE p.id = :id
        """, nativeQuery = true)
    Optional<PhieuGiamGiaResponse> getDetailPhieuGiamGia(@Param("id") String id);

    Optional<PhieuGiamGia> findByMaPhieuGiamGia(String maPhieuGiamGia);
}
