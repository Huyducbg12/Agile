package udpm.hn.banmaytinh.core.admin.staff.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.NhanVien;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.NhanVienRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ADStaffRepository extends NhanVienRepository {

    @Query(
            value = """
                    SELECT nv
                    FROM NhanVien nv
                    LEFT JOIN nv.taiKhoan tk
                    WHERE (:name IS NULL OR nv.tenNhanVien LIKE CONCAT('%', :name, '%'))
                      AND (:status IS NULL OR nv.status = :status)
                      AND (:role IS NULL OR tk.phanQuyen.maPhanQuyen = :role)
                      AND (:key IS NULL OR nv.email LIKE CONCAT('%', :key, '%')
                                       OR nv.soDienThoai LIKE CONCAT('%', :key, '%')
                                       OR nv.maNhanVien LIKE CONCAT('%', :key, '%'))
                    ORDER BY nv.lastModifiedDate DESC
                    """,
            countQuery = """
                    SELECT COUNT(nv.id)
                    FROM NhanVien nv
                    LEFT JOIN nv.taiKhoan tk
                    WHERE (:name IS NULL OR nv.tenNhanVien LIKE CONCAT('%', :name, '%'))
                      AND (:status IS NULL OR nv.status = :status)
                      AND (:role IS NULL OR tk.phanQuyen.maPhanQuyen = :role)
                      AND (:key IS NULL OR nv.email LIKE CONCAT('%', :key, '%')
                                       OR nv.soDienThoai LIKE CONCAT('%', :key, '%')
                                       OR nv.maNhanVien LIKE CONCAT('%', :key, '%'))
                    """
    )
    Page<NhanVien> getAllStaff(
            Pageable pageable,
            @Param("name") String name,
            @Param("key") String key,
            @Param("status") EntityStatus status,
            @Param("role") String role
    );

    Optional<NhanVien> findBySoDienThoai(String soDienThoai);

    Optional<NhanVien> findByEmail(String email);

    Optional<NhanVien> findByCccd(String cccd);

    @Query("SELECT nv.maNhanVien FROM NhanVien nv WHERE nv.maNhanVien LIKE :pattern")
    List<String> findStaffCodesByPattern(@Param("pattern") String pattern);
}
