package udpm.hn.banmaytinh.core.admin.customer.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.KhachHang;
import udpm.hn.banmaytinh.repository.KhachHangRepository;

import java.util.List;

@Repository
public interface ADCustomerRepository extends KhachHangRepository {

    @Query(value = """
            SELECT kh
            FROM KhachHang kh
            WHERE
                (:keyword IS NULL OR :keyword = '' OR
                 kh.tenKhachHang LIKE CONCAT('%', :keyword, '%') OR
                 kh.sdt LIKE CONCAT('%', :keyword, '%') OR
                 kh.maKhachHang LIKE CONCAT('%', :keyword, '%') OR
                 kh.email LIKE CONCAT('%', :keyword, '%'))
                AND (:customerStatus IS NULL OR kh.status = :customerStatus)
                AND (:customerGender IS NULL OR :customerGender = '' OR kh.gioiTinh = :customerGender)
            ORDER BY kh.createdDate DESC
            """,
            countQuery = """
            SELECT COUNT(kh.id)
            FROM KhachHang kh
            WHERE
                (:keyword IS NULL OR :keyword = '' OR
                 kh.tenKhachHang LIKE CONCAT('%', :keyword, '%') OR
                 kh.sdt LIKE CONCAT('%', :keyword, '%') OR
                 kh.maKhachHang LIKE CONCAT('%', :keyword, '%') OR
                 kh.email LIKE CONCAT('%', :keyword, '%'))
                AND (:customerStatus IS NULL OR kh.status = :customerStatus)
                AND (:customerGender IS NULL OR :customerGender = '' OR kh.gioiTinh = :customerGender)
            """)
    Page<KhachHang> getAllCustomers(Pageable pageable,
                                           @Param("keyword") String keyword,
                                           @Param("customerStatus") udpm.hn.banmaytinh.infrastructure.constant.EntityStatus customerStatus,
                                           @Param("customerGender") String customerGender);

    @Query("SELECT kh FROM KhachHang kh WHERE kh.sdt = :phone")
    List<KhachHang> findByExactPhone(@Param("phone") String phone);

    List<KhachHang> findByEmail(String email);

    @Query("SELECT kh.maKhachHang FROM KhachHang kh WHERE kh.maKhachHang LIKE :pattern")
    List<String> findCustomerCodesByPattern(@Param("pattern") String pattern);
}
