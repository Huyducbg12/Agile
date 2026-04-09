package udpm.hn.banmaytinh.core.admin.inventory.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.inventory.model.response.AdInventoryResponse;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.repository.SanPhamChiTietRepository;

@Repository
public interface AdInventoryRepository extends SanPhamChiTietRepository {

    @Query(value = """
            SELECT
                spct.id AS id,
                sp.ma AS productCode,
                sp.ten_san_pham AS productName,
                spct.ma AS productDetailCode,
                asp.duong_dan_anh AS image,
                ms.ten_mau_sac AS colorName,
                r.ten_ram AS ramName,
                oc.ten_o_cung AS storageName,
                c.ten_cpu AS cpuName,
                g.ten_gpu AS gpuName,
                spct.gia_ban AS price,
                spct.so_luong AS quantity,
                spct.trang_thai AS status,
                spct.last_modified_date AS lastModifiedDate
            FROM san_pham_chi_tiet spct
            LEFT JOIN san_pham sp ON spct.id_san_pham = sp.id
            LEFT JOIN anh_san_pham asp ON spct.id_anh_san_pham = asp.id
            LEFT JOIN mau_sac ms ON spct.id_mau_sac = ms.id
            LEFT JOIN ram r ON spct.id_ram = r.id
            LEFT JOIN o_cung oc ON spct.id_o_cung = oc.id
            LEFT JOIN cpu c ON spct.id_cpu = c.id
            LEFT JOIN gpu g ON spct.id_gpu = g.id
            WHERE (:keyword IS NULL OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(spct.ma) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(sp.ma) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:productId IS NULL OR sp.id = :productId)
              AND (:status IS NULL OR spct.trang_thai = :status)
              AND (:lowStockOnly IS NULL OR :lowStockOnly = 0 OR spct.so_luong <= :lowStockThreshold)
            ORDER BY spct.last_modified_date DESC, spct.created_date DESC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM san_pham_chi_tiet spct
            LEFT JOIN san_pham sp ON spct.id_san_pham = sp.id
            WHERE (:keyword IS NULL OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(spct.ma) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(sp.ma) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:productId IS NULL OR sp.id = :productId)
              AND (:status IS NULL OR spct.trang_thai = :status)
              AND (:lowStockOnly IS NULL OR :lowStockOnly = 0 OR spct.so_luong <= :lowStockThreshold)
            """,
            nativeQuery = true)
    Page<AdInventoryResponse> getInventoryPage(
            @Param("keyword") String keyword,
            @Param("productId") String productId,
            @Param("status") Integer status,
            @Param("lowStockOnly") Integer lowStockOnly,
            @Param("lowStockThreshold") Integer lowStockThreshold,
            Pageable pageable
    );
}
