package udpm.hn.banmaytinh.core.admin.sanpham.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.sanpham.model.response.SanPhamResponse;
import udpm.hn.banmaytinh.entity.SanPham;
import udpm.hn.banmaytinh.repository.SanPhamRepository;

import java.util.Optional;

@Repository
public interface ADSanPhamRepository extends SanPhamRepository {

    @Query(value = """
        SELECT
            ROW_NUMBER() OVER (ORDER BY sp.created_date ASC) AS orderNumber,
            sp.id AS id,
            sp.ma AS ma,
            sp.ten_san_pham AS tenSanPham,
            sp.id_man_hinh AS manHinhId,
            mh.ten_man_hinh AS tenManHinh,
            sp.id_thuong_hieu AS thuongHieuId,
            th.ten_thuong_hieu AS tenThuongHieu,
            sp.id_pin AS pinId,
            p.ten_pin AS tenPin,
            sp.id_cong_ket_noi AS congKetNoiId,
            ckn.ten_cong_ket_noi AS tenCongKetNoi,
            sp.id_he_dieu_hanh AS heDieuHanhId,
            hdh.he_dieu_hanh AS tenHeDieuHanh,
            (
                SELECT COUNT(*)
                FROM san_pham_chi_tiet spct
                WHERE spct.id_san_pham = sp.id
                  AND spct.trang_thai = 1
            ) AS variantCount,
            (
                SELECT COALESCE(SUM(spct.so_luong), 0)
                FROM san_pham_chi_tiet spct
                WHERE spct.id_san_pham = sp.id
                  AND spct.trang_thai = 1
            ) AS totalQuantity,
            sp.trang_thai AS status,
            sp.created_date AS createdDate
        FROM san_pham sp
        LEFT JOIN man_hinh mh ON sp.id_man_hinh = mh.id
        LEFT JOIN thuong_hieu th ON sp.id_thuong_hieu = th.id
        LEFT JOIN pin p ON sp.id_pin = p.id
        LEFT JOIN cong_ket_noi ckn ON sp.id_cong_ket_noi = ckn.id
        LEFT JOIN he_dieu_hanh hdh ON sp.id_he_dieu_hanh = hdh.id
        WHERE
            (:ma IS NULL OR sp.ma LIKE CONCAT('%', :ma, '%'))
            AND (:tenSanPham IS NULL OR sp.ten_san_pham LIKE CONCAT('%', :tenSanPham, '%'))
            AND (:thuongHieuId IS NULL OR sp.id_thuong_hieu = :thuongHieuId)
            AND (:status IS NULL OR sp.trang_thai = :status)
        ORDER BY sp.created_date ASC
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM san_pham sp
        WHERE
            (:ma IS NULL OR sp.ma LIKE CONCAT('%', :ma, '%'))
            AND (:tenSanPham IS NULL OR sp.ten_san_pham LIKE CONCAT('%', :tenSanPham, '%'))
            AND (:thuongHieuId IS NULL OR sp.id_thuong_hieu = :thuongHieuId)
            AND (:status IS NULL OR sp.trang_thai = :status)
        """,
            nativeQuery = true)
    Page<SanPhamResponse> findAllSanPham(
            @Param("ma") String ma,
            @Param("tenSanPham") String tenSanPham,
            @Param("thuongHieuId") String thuongHieuId,
            @Param("status") Integer status,
            Pageable pageable
    );

    @Query(value = """
        SELECT
            1 AS orderNumber,
            sp.id AS id,
            sp.ma AS ma,
            sp.ten_san_pham AS tenSanPham,
            sp.id_man_hinh AS manHinhId,
            mh.ten_man_hinh AS tenManHinh,
            sp.id_thuong_hieu AS thuongHieuId,
            th.ten_thuong_hieu AS tenThuongHieu,
            sp.id_pin AS pinId,
            p.ten_pin AS tenPin,
            sp.id_cong_ket_noi AS congKetNoiId,
            ckn.ten_cong_ket_noi AS tenCongKetNoi,
            sp.id_he_dieu_hanh AS heDieuHanhId,
            hdh.he_dieu_hanh AS tenHeDieuHanh,
            (
                SELECT COUNT(*)
                FROM san_pham_chi_tiet spct
                WHERE spct.id_san_pham = sp.id
                  AND spct.trang_thai = 1
            ) AS variantCount,
            (
                SELECT COALESCE(SUM(spct.so_luong), 0)
                FROM san_pham_chi_tiet spct
                WHERE spct.id_san_pham = sp.id
                  AND spct.trang_thai = 1
            ) AS totalQuantity,
            sp.trang_thai AS status,
            sp.created_date AS createdDate
        FROM san_pham sp
        LEFT JOIN man_hinh mh ON sp.id_man_hinh = mh.id
        LEFT JOIN thuong_hieu th ON sp.id_thuong_hieu = th.id
        LEFT JOIN pin p ON sp.id_pin = p.id
        LEFT JOIN cong_ket_noi ckn ON sp.id_cong_ket_noi = ckn.id
        LEFT JOIN he_dieu_hanh hdh ON sp.id_he_dieu_hanh = hdh.id
        WHERE sp.id = :id
        """, nativeQuery = true)
    Optional<SanPhamResponse> getDetailSanPham(@Param("id") String id);

    Optional<SanPham> findByMa(String ma);
}
