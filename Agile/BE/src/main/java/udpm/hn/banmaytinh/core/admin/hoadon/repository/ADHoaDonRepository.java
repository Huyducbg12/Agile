package udpm.hn.banmaytinh.core.admin.hoadon.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.core.admin.hoadon.model.request.ADHoaDonSearchRequest;
import udpm.hn.banmaytinh.core.admin.hoadon.model.response.ADHoaDonResponse;
import udpm.hn.banmaytinh.repository.HoaDonRepository;

@Repository
public interface ADHoaDonRepository extends HoaDonRepository {

    @Query(value = """
            SELECT
                hd.id AS id,
                hd.ma_hoa_don AS maHoaDon,
                nv.ma_nhan_vien AS maNhanVien,
                nv.ten_nhan_vien AS tenNhanVien,
                kh.ma_khach_hang AS maKhachHang,
                kh.ten_khach_hang AS tenKhachHang,
                hd.loai_don AS loaiDon,
                hd.created_date AS createdDate,
                hd.phi_van_chuyen AS phiVanChuyen,
                hd.tong_tien AS tongTien,
                hd.tong_tien_sau_giam AS tongTienSauGiam,
                hd.ten_nguoi_nhan AS tenNguoiNhan,
                hd.so_dien_thoai_nguoi_nhan AS soDienThoaiNguoiNhan,
                hd.ngay_thanh_toan AS ngayThanhToan,
                hd.trang_thai AS trangThai,
                CASE
                    WHEN hd.trang_thai = 0 THEN 'CANCELLED'
                    WHEN hd.ngay_thanh_toan IS NULL THEN 'DRAFT'
                    ELSE 'COMPLETED'
                END AS orderStatusCode
            FROM hoa_don hd
            LEFT JOIN nhan_vien nv ON nv.id = hd.id_nhan_vien
            LEFT JOIN khach_hang kh ON kh.id = hd.id_khach_hang
            WHERE
                (:#{#request.keyword} IS NULL OR :#{#request.keyword} = '' OR
                 hd.ma_hoa_don LIKE CONCAT('%', :#{#request.keyword}, '%') OR
                 kh.ten_khach_hang LIKE CONCAT('%', :#{#request.keyword}, '%') OR
                 kh.sdt LIKE CONCAT('%', :#{#request.keyword}, '%') OR
                 nv.ten_nhan_vien LIKE CONCAT('%', :#{#request.keyword}, '%'))
                AND (:#{#request.loaiDon} IS NULL OR :#{#request.loaiDon} = '' OR hd.loai_don = :#{#request.loaiDon})
                AND (:#{#request.trangThai} IS NULL OR hd.trang_thai = :#{#request.trangThai})
            ORDER BY hd.created_date DESC
            """,
            countQuery = """
            SELECT COUNT(1)
            FROM hoa_don hd
            LEFT JOIN nhan_vien nv ON nv.id = hd.id_nhan_vien
            LEFT JOIN khach_hang kh ON kh.id = hd.id_khach_hang
            WHERE
                (:#{#request.keyword} IS NULL OR :#{#request.keyword} = '' OR
                 hd.ma_hoa_don LIKE CONCAT('%', :#{#request.keyword}, '%') OR
                 kh.ten_khach_hang LIKE CONCAT('%', :#{#request.keyword}, '%') OR
                 kh.sdt LIKE CONCAT('%', :#{#request.keyword}, '%') OR
                 nv.ten_nhan_vien LIKE CONCAT('%', :#{#request.keyword}, '%'))
                AND (:#{#request.loaiDon} IS NULL OR :#{#request.loaiDon} = '' OR hd.loai_don = :#{#request.loaiDon})
                AND (:#{#request.trangThai} IS NULL OR hd.trang_thai = :#{#request.trangThai})
            """,
            nativeQuery = true)
    Page<ADHoaDonResponse> getAllHoaDon(Pageable pageable, @Param("request") ADHoaDonSearchRequest request);
}
