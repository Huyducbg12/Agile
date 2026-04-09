package udpm.hn.banmaytinh.core.admin.thuonghieu.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.thuonghieu.model.request.ThuongHieuRequest;
import udpm.hn.banmaytinh.core.admin.thuonghieu.repository.ADThuongHieuRepository;
import udpm.hn.banmaytinh.core.admin.thuonghieu.service.ThuongHieuService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.ThuongHieu;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ThuongHieuServiceImpl implements ThuongHieuService {

    private final ADThuongHieuRepository thuongHieuRepository;

    @Override
    public ResponseObject<?> findAllThuongHieu(ThuongHieuRequest request) {
        Pageable pageable = Helper.createPageable(request, "created_date");
        return new ResponseObject<>(
                PageableObject.of(
                        thuongHieuRepository.findAllThuongHieu(
                                request.getMaThuongHieu(),
                                request.getTenThuongHieu(),
                                request.getStatus(),
                                pageable
                        )
                ),
                HttpStatus.OK,
                "Lay danh sach thuong hieu thanh cong"
        );
    }

    @Override
    public ResponseObject<?> taoThuongHieu(ThuongHieu thuongHieu) {
        if (thuongHieu.getMaThuongHieu() == null || thuongHieu.getMaThuongHieu().trim().isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ma thuong hieu khong duoc de trong");
        }
        if (thuongHieu.getTenThuongHieu() == null || thuongHieu.getTenThuongHieu().trim().isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ten thuong hieu khong duoc de trong");
        }

        if (thuongHieu.getId() != null && !thuongHieu.getId().isEmpty()) {
            Optional<ThuongHieu> existingOpt = thuongHieuRepository.findById(thuongHieu.getId());
            if (existingOpt.isEmpty()) {
                return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay thuong hieu de cap nhat");
            }

            String newCode = Helper.generateCodeFromName(thuongHieu.getMaThuongHieu()).replace(" ", "");
            Optional<ThuongHieu> byCode = thuongHieuRepository.findByMaThuongHieu(newCode);
            if (byCode.isPresent() && !byCode.get().getId().equals(thuongHieu.getId())) {
                return new ResponseObject<>(null, HttpStatus.CONFLICT, "Ma thuong hieu da ton tai");
            }

            ThuongHieu existing = existingOpt.get();
            existing.setMaThuongHieu(newCode);
            existing.setTenThuongHieu(Helper.replaceManySpaceToOneSpace(thuongHieu.getTenThuongHieu()));
            thuongHieuRepository.save(existing);
            return new ResponseObject<>(existing, HttpStatus.OK, "Cap nhat thuong hieu thanh cong");
        }

        String maThuongHieu = Helper.generateCodeFromName(thuongHieu.getMaThuongHieu()).replace(" ", "");
        Optional<ThuongHieu> byCode = thuongHieuRepository.findByMaThuongHieu(maThuongHieu);
        if (byCode.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.CONFLICT, "Ma thuong hieu da ton tai");
        }

        thuongHieu.setMaThuongHieu(maThuongHieu);
        thuongHieu.setTenThuongHieu(Helper.replaceManySpaceToOneSpace(thuongHieu.getTenThuongHieu()));
        thuongHieu.setStatus(EntityStatus.ACTIVE);
        ThuongHieu saved = thuongHieuRepository.save(thuongHieu);
        return new ResponseObject<>(saved, HttpStatus.CREATED, "Them thuong hieu thanh cong");
    }

    @Override
    public ResponseObject<?> getDetailThuongHieu(String id) {
        return new ResponseObject<>(thuongHieuRepository.getDetailThuongHieu(id), HttpStatus.OK, "Lay chi tiet thuong hieu thanh cong");
    }

    @Override
    public ResponseObject<?> deleteThuongHieu(String id) {
        Optional<ThuongHieu> existing = thuongHieuRepository.findById(id);
        if (existing.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay thuong hieu");
        }
        thuongHieuRepository.deleteById(id);
        return new ResponseObject<>(id, HttpStatus.OK, "Xoa thuong hieu thanh cong");
    }

    @Override
    public ResponseObject<?> changeStatusThuongHieu(String id) {
        Optional<ThuongHieu> existing = thuongHieuRepository.findById(id);
        if (existing.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay thuong hieu");
        }
        ThuongHieu thuongHieu = existing.get();
        if (thuongHieu.getStatus() == EntityStatus.ACTIVE) {
            thuongHieu.setStatus(EntityStatus.INACTIVE);
        } else {
            thuongHieu.setStatus(EntityStatus.ACTIVE);
        }
        thuongHieuRepository.save(thuongHieu);
        return new ResponseObject<>(thuongHieu, HttpStatus.OK, "Thay doi trang thai thanh cong");
    }
}
