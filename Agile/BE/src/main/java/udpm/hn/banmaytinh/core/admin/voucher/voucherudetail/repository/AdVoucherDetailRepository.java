package udpm.hn.banmaytinh.core.admin.voucher.voucherudetail.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;
import udpm.hn.banmaytinh.entity.PhieuGiamGiaChiTiet;
import udpm.hn.banmaytinh.repository.PhieuGiamGiaChiTietRepository;

import java.util.List;
import java.util.Optional;

public interface AdVoucherDetailRepository extends PhieuGiamGiaChiTietRepository {

    List<PhieuGiamGiaChiTiet> findAllByPhieuGiamGia(PhieuGiamGia phieuGiamGia);

    void deleteByPhieuGiamGia(PhieuGiamGia phieuGiamGia);

    Optional<PhieuGiamGiaChiTiet> findByPhieuGiamGia_IdAndKhachHang_Id(String phieuGiamGiaId, String khachHangId);

    long countByPhieuGiamGia_Id(String phieuGiamGiaId);

    @Query("SELECT ct.maPhieuGiamGiaChiTiet FROM PhieuGiamGiaChiTiet ct WHERE ct.maPhieuGiamGiaChiTiet LIKE :pattern")
    List<String> findDetailCodesByPattern(@Param("pattern") String pattern);
}
