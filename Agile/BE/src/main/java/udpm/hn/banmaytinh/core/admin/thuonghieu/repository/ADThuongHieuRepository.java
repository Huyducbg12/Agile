package udpm.hn.banmaytinh.core.admin.thuonghieu.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.thuonghieu.model.response.ThuongHieuResponse;
import udpm.hn.banmaytinh.entity.ThuongHieu;
import udpm.hn.banmaytinh.repository.ThuongHieuRepository;

import java.util.Optional;

@Repository
public interface ADThuongHieuRepository extends ThuongHieuRepository {

    @Query(value = """
        SELECT
            ROW_NUMBER() OVER (ORDER BY t.created_date ASC) AS orderNumber,
            t.id AS id,
            t.ma_thuong_hieu AS maThuongHieu,
            t.ten_thuong_hieu AS tenThuongHieu,
            t.trang_thai AS status,
            t.created_date AS createdDate
        FROM thuong_hieu t
        WHERE
            (:maThuongHieu IS NULL OR t.ma_thuong_hieu LIKE CONCAT('%', :maThuongHieu, '%'))
            AND (:tenThuongHieu IS NULL OR t.ten_thuong_hieu LIKE CONCAT('%', :tenThuongHieu, '%'))
            AND (:status IS NULL OR t.trang_thai = :status)
        ORDER BY t.created_date ASC
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM thuong_hieu t
        WHERE
            (:maThuongHieu IS NULL OR t.ma_thuong_hieu LIKE CONCAT('%', :maThuongHieu, '%'))
            AND (:tenThuongHieu IS NULL OR t.ten_thuong_hieu LIKE CONCAT('%', :tenThuongHieu, '%'))
            AND (:status IS NULL OR t.trang_thai = :status)
        """,
            nativeQuery = true)
    Page<ThuongHieuResponse> findAllThuongHieu(
            @Param("maThuongHieu") String maThuongHieu,
            @Param("tenThuongHieu") String tenThuongHieu,
            @Param("status") Integer status,
            Pageable pageable
    );

    @Query(value = """
        SELECT
            1 AS orderNumber,
            t.id AS id,
            t.ma_thuong_hieu AS maThuongHieu,
            t.ten_thuong_hieu AS tenThuongHieu,
            t.trang_thai AS status,
            t.created_date AS createdDate
        FROM thuong_hieu t
        WHERE t.id = :id
        """, nativeQuery = true)
    Optional<ThuongHieuResponse> getDetailThuongHieu(@Param("id") String id);

    Optional<ThuongHieu> findByMaThuongHieu(String maThuongHieu);
}
