package udpm.hn.banmaytinh.core.admin.inventory.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.inventory.model.response.AdInventoryHistoryResponse;
import udpm.hn.banmaytinh.entity.LichSuTonKho;
import udpm.hn.banmaytinh.infrastructure.constant.InventoryChangeType;
import udpm.hn.banmaytinh.repository.LichSuTonKhoRepository;

@Repository
public interface AdInventoryHistoryRepository extends LichSuTonKhoRepository {

    @Query(value = """
            SELECT
                ls.id AS id,
                ls.ma_lich_su AS historyCode,
                spct.id AS productDetailId,
                spct.ma AS productDetailCode,
                sp.ten_san_pham AS productName,
                ls.loai_bien_dong AS changeType,
                ls.so_luong_truoc AS beforeQuantity,
                ls.so_luong_thay_doi AS changeQuantity,
                ls.so_luong_sau AS afterQuantity,
                ls.ly_do AS reason,
                ls.ma_tham_chieu AS referenceCode,
                ls.ghi_chu AS note,
                ls.ten_nguoi_thuc_hien AS actorName,
                ls.thoi_gian_thuc_hien AS actionTime
            FROM lich_su_ton_kho ls
            JOIN san_pham_chi_tiet spct ON ls.id_san_pham_chi_tiet = spct.id
            LEFT JOIN san_pham sp ON spct.id_san_pham = sp.id
            WHERE (:productDetailId IS NULL OR spct.id = :productDetailId)
              AND (:changeType IS NULL OR ls.loai_bien_dong = :changeType)
              AND (:referenceCode IS NULL OR LOWER(ls.ma_tham_chieu) LIKE LOWER(CONCAT('%', :referenceCode, '%')))
              AND (:fromDate IS NULL OR ls.thoi_gian_thuc_hien >= :fromDate)
              AND (:toDate IS NULL OR ls.thoi_gian_thuc_hien <= :toDate)
            ORDER BY ls.thoi_gian_thuc_hien DESC, ls.created_date DESC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM lich_su_ton_kho ls
            JOIN san_pham_chi_tiet spct ON ls.id_san_pham_chi_tiet = spct.id
            WHERE (:productDetailId IS NULL OR spct.id = :productDetailId)
              AND (:changeType IS NULL OR ls.loai_bien_dong = :changeType)
              AND (:referenceCode IS NULL OR LOWER(ls.ma_tham_chieu) LIKE LOWER(CONCAT('%', :referenceCode, '%')))
              AND (:fromDate IS NULL OR ls.thoi_gian_thuc_hien >= :fromDate)
              AND (:toDate IS NULL OR ls.thoi_gian_thuc_hien <= :toDate)
            """,
            nativeQuery = true)
    Page<AdInventoryHistoryResponse> getInventoryHistoryPage(
            @Param("productDetailId") String productDetailId,
            @Param("changeType") InventoryChangeType changeType,
            @Param("referenceCode") String referenceCode,
            @Param("fromDate") java.time.LocalDateTime fromDate,
            @Param("toDate") java.time.LocalDateTime toDate,
            Pageable pageable
    );
}
