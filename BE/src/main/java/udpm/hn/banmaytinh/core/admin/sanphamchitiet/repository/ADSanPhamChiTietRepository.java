package udpm.hn.banmaytinh.core.admin.sanphamchitiet.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.response.SanPhamChiTietResponse;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.repository.SanPhamChiTietRepository;

import java.util.Optional;

@Repository
public interface ADSanPhamChiTietRepository extends SanPhamChiTietRepository {

    @Query(value = """
        SELECT
            ROW_NUMBER() OVER (ORDER BY spct.created_date ASC) AS orderNumber,
            spct.id AS id,
            spct.ma AS ma,
            spct.id_san_pham AS sanPhamId,
            sp.ten_san_pham AS tenSanPham,
            sp.ma AS maSanPham,
            spct.id_imei AS imeiId,
            i.imei AS imei,
            spct.id_mau_sac AS mauSacId,
            ms.ten_mau_sac AS tenMauSac,
            spct.id_ram AS ramId,
            r.ten_ram AS tenRam,
            spct.id_o_cung AS oCungId,
            oc.ten_o_cung AS tenOCung,
            spct.id_chat_lieu AS chatLieuId,
            cl.ma_chat_lieu AS maChatLieu,
            spct.id_gpu AS gpuId,
            g.ten_gpu AS tenGpu,
            spct.id_cpu AS cpuId,
            c.ten_cpu AS tenCpu,
            asp.id AS anhSanPhamId,
            asp.ma_anh_san_pham AS maAnhSanPham,
            asp.thu_tu AS thuTuAnhSanPham,
            asp.duong_dan_anh AS duongDanAnh,
            spct.gia_ban AS giaBan,
            spct.so_luong AS soLuong,
            spct.trang_thai AS status,
            spct.created_date AS createdDate
        FROM san_pham_chi_tiet spct
        LEFT JOIN san_pham sp ON spct.id_san_pham = sp.id
        LEFT JOIN imei i ON spct.id_imei = i.id
        LEFT JOIN anh_san_pham asp ON spct.id_anh_san_pham = asp.id
        LEFT JOIN mau_sac ms ON spct.id_mau_sac = ms.id
        LEFT JOIN ram r ON spct.id_ram = r.id
        LEFT JOIN o_cung oc ON spct.id_o_cung = oc.id
        LEFT JOIN chat_lieu cl ON spct.id_chat_lieu = cl.id
        LEFT JOIN gpu g ON spct.id_gpu = g.id
        LEFT JOIN cpu c ON spct.id_cpu = c.id
        WHERE
            (:ma IS NULL OR spct.ma LIKE CONCAT('%', :ma, '%'))
            AND (:sanPhamId IS NULL OR spct.id_san_pham = :sanPhamId)
            AND (:status IS NULL OR spct.trang_thai = :status)
        ORDER BY spct.created_date ASC
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM san_pham_chi_tiet spct
        WHERE
            (:ma IS NULL OR spct.ma LIKE CONCAT('%', :ma, '%'))
            AND (:sanPhamId IS NULL OR spct.id_san_pham = :sanPhamId)
            AND (:status IS NULL OR spct.trang_thai = :status)
        """,
            nativeQuery = true)
    Page<SanPhamChiTietResponse> findAllSanPhamChiTiet(
            @Param("ma") String ma,
            @Param("sanPhamId") String sanPhamId,
            @Param("status") Integer status,
            Pageable pageable
    );

    @Query(value = """
        SELECT
            1 AS orderNumber,
            spct.id AS id,
            spct.ma AS ma,
            spct.id_san_pham AS sanPhamId,
            sp.ten_san_pham AS tenSanPham,
            sp.ma AS maSanPham,
            spct.id_imei AS imeiId,
            i.imei AS imei,
            spct.id_mau_sac AS mauSacId,
            ms.ten_mau_sac AS tenMauSac,
            spct.id_ram AS ramId,
            r.ten_ram AS tenRam,
            spct.id_o_cung AS oCungId,
            oc.ten_o_cung AS tenOCung,
            spct.id_chat_lieu AS chatLieuId,
            cl.ma_chat_lieu AS maChatLieu,
            spct.id_gpu AS gpuId,
            g.ten_gpu AS tenGpu,
            spct.id_cpu AS cpuId,
            c.ten_cpu AS tenCpu,
            asp.id AS anhSanPhamId,
            asp.ma_anh_san_pham AS maAnhSanPham,
            asp.thu_tu AS thuTuAnhSanPham,
            asp.duong_dan_anh AS duongDanAnh,
            spct.gia_ban AS giaBan,
            spct.so_luong AS soLuong,
            spct.trang_thai AS status,
            spct.created_date AS createdDate
        FROM san_pham_chi_tiet spct
        LEFT JOIN san_pham sp ON spct.id_san_pham = sp.id
        LEFT JOIN imei i ON spct.id_imei = i.id
        LEFT JOIN anh_san_pham asp ON spct.id_anh_san_pham = asp.id
        LEFT JOIN mau_sac ms ON spct.id_mau_sac = ms.id
        LEFT JOIN ram r ON spct.id_ram = r.id
        LEFT JOIN o_cung oc ON spct.id_o_cung = oc.id
        LEFT JOIN chat_lieu cl ON spct.id_chat_lieu = cl.id
        LEFT JOIN gpu g ON spct.id_gpu = g.id
        LEFT JOIN cpu c ON spct.id_cpu = c.id
        WHERE spct.id = :id
        """, nativeQuery = true)
    Optional<SanPhamChiTietResponse> getDetailSanPhamChiTiet(@Param("id") String id);

    Optional<SanPhamChiTiet> findByMa(String ma);
}
