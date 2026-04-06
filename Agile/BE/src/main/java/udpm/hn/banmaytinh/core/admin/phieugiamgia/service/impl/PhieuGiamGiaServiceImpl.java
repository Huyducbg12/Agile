package udpm.hn.banmaytinh.core.admin.phieugiamgia.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.phieugiamgia.model.request.PhieuGiamGiaRequest;
import udpm.hn.banmaytinh.core.admin.phieugiamgia.repository.ADPhieuGiamGiaRepository;
import udpm.hn.banmaytinh.core.admin.phieugiamgia.service.PhieuGiamGiaService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PhieuGiamGiaServiceImpl implements PhieuGiamGiaService {

    private final ADPhieuGiamGiaRepository phieuGiamGiaRepository;

    @Override
    public ResponseObject<?> findAllPhieuGiamGia(PhieuGiamGiaRequest request) {
        Pageable pageable = Helper.createPageable(request, "created_date");
        return new ResponseObject<>(
                PageableObject.of(
                        phieuGiamGiaRepository.findAllPhieuGiamGia(
                                request.getMaPhieuGiamGia(),
                                request.getTenPhieu(),
                                request.getLoaiPhieu(),
                                request.getStatus(),
                                pageable
                        )
                ),
                HttpStatus.OK,
                "Lay danh sach phieu giam gia thanh cong"
        );
    }

    @Override
    public ResponseObject<?> taoPhieuGiamGia(PhieuGiamGia phieuGiamGia) {
        if (phieuGiamGia.getMaPhieuGiamGia() == null || phieuGiamGia.getMaPhieuGiamGia().trim().isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ma phieu giam gia khong duoc de trong");
        }
        if (phieuGiamGia.getTenPhieu() == null || phieuGiamGia.getTenPhieu().trim().isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ten phieu khong duoc de trong");
        }

        if (phieuGiamGia.getId() != null && !phieuGiamGia.getId().isEmpty()) {
            Optional<PhieuGiamGia> existingOpt = phieuGiamGiaRepository.findById(phieuGiamGia.getId());
            if (existingOpt.isEmpty()) {
                return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay phieu giam gia de cap nhat");
            }

            String ma = Helper.generateCodeFromName(phieuGiamGia.getMaPhieuGiamGia()).replace(" ", "");
            Optional<PhieuGiamGia> byCode = phieuGiamGiaRepository.findByMaPhieuGiamGia(ma);
            if (byCode.isPresent() && !byCode.get().getId().equals(phieuGiamGia.getId())) {
                return new ResponseObject<>(null, HttpStatus.CONFLICT, "Ma phieu giam gia da ton tai");
            }

            PhieuGiamGia existing = existingOpt.get();
            existing.setMaPhieuGiamGia(ma);
            existing.setTenPhieu(Helper.replaceManySpaceToOneSpace(phieuGiamGia.getTenPhieu()));
            existing.setLoaiPhieu(phieuGiamGia.getLoaiPhieu());
            existing.setPhanTramGiamGia(phieuGiamGia.getPhanTramGiamGia());
            existing.setSoTienGiam(phieuGiamGia.getSoTienGiam());
            existing.setGiamToiDa(phieuGiamGia.getGiamToiDa());
            existing.setNgayBatDau(phieuGiamGia.getNgayBatDau());
            existing.setNgayKetThuc(phieuGiamGia.getNgayKetThuc());
            existing.setGhiChu(phieuGiamGia.getGhiChu());
            phieuGiamGiaRepository.save(existing);
            return new ResponseObject<>(existing, HttpStatus.OK, "Cap nhat phieu giam gia thanh cong");
        }

        String ma = Helper.generateCodeFromName(phieuGiamGia.getMaPhieuGiamGia()).replace(" ", "");
        Optional<PhieuGiamGia> byCode = phieuGiamGiaRepository.findByMaPhieuGiamGia(ma);
        if (byCode.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.CONFLICT, "Ma phieu giam gia da ton tai");
        }

        phieuGiamGia.setMaPhieuGiamGia(ma);
        phieuGiamGia.setTenPhieu(Helper.replaceManySpaceToOneSpace(phieuGiamGia.getTenPhieu()));
        phieuGiamGia.setStatus(EntityStatus.ACTIVE);
        PhieuGiamGia saved = phieuGiamGiaRepository.save(phieuGiamGia);
        return new ResponseObject<>(saved, HttpStatus.CREATED, "Them phieu giam gia thanh cong");
    }

    @Override
    public ResponseObject<?> getDetailPhieuGiamGia(String id) {
        return new ResponseObject<>(phieuGiamGiaRepository.getDetailPhieuGiamGia(id), HttpStatus.OK, "Lay chi tiet phieu giam gia thanh cong");
    }

    @Override
    public ResponseObject<?> deletePhieuGiamGia(String id) {
        Optional<PhieuGiamGia> existing = phieuGiamGiaRepository.findById(id);
        if (existing.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay phieu giam gia");
        }
        phieuGiamGiaRepository.deleteById(id);
        return new ResponseObject<>(id, HttpStatus.OK, "Xoa phieu giam gia thanh cong");
    }

    @Override
    public ResponseObject<?> changeStatusPhieuGiamGia(String id) {
        Optional<PhieuGiamGia> existing = phieuGiamGiaRepository.findById(id);
        if (existing.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay phieu giam gia");
        }
        PhieuGiamGia phieuGiamGia = existing.get();
        if (phieuGiamGia.getStatus() == EntityStatus.ACTIVE) {
            phieuGiamGia.setStatus(EntityStatus.INACTIVE);
        } else {
            phieuGiamGia.setStatus(EntityStatus.ACTIVE);
        }
        phieuGiamGiaRepository.save(phieuGiamGia);
        return new ResponseObject<>(phieuGiamGia, HttpStatus.OK, "Thay doi trang thai thanh cong");
    }
}
