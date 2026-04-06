package udpm.hn.banmaytinh.core.admin.sanpham.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.sanpham.model.request.SanPhamRequest;
import udpm.hn.banmaytinh.core.admin.sanpham.repository.ADSanPhamRepository;
import udpm.hn.banmaytinh.core.admin.sanpham.service.SanPhamService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.CongKetNoi;
import udpm.hn.banmaytinh.entity.HeDieuHanh;
import udpm.hn.banmaytinh.entity.ManHinh;
import udpm.hn.banmaytinh.entity.Pin;
import udpm.hn.banmaytinh.entity.SanPham;
import udpm.hn.banmaytinh.entity.ThuongHieu;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.CongKetNoiRepository;
import udpm.hn.banmaytinh.repository.HeDieuHanhRepository;
import udpm.hn.banmaytinh.repository.ManHinhRepository;
import udpm.hn.banmaytinh.repository.PinRepository;
import udpm.hn.banmaytinh.repository.ThuongHieuRepository;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SanPhamServiceImpl implements SanPhamService {

    private final ADSanPhamRepository sanPhamRepository;
    private final ManHinhRepository manHinhRepository;
    private final ThuongHieuRepository thuongHieuRepository;
    private final PinRepository pinRepository;
    private final CongKetNoiRepository congKetNoiRepository;
    private final HeDieuHanhRepository heDieuHanhRepository;

    @Override
    public ResponseObject<?> findAllSanPham(SanPhamRequest request) {
        Pageable pageable = Helper.createPageable(request, "created_date");
        return new ResponseObject<>(
                PageableObject.of(
                        sanPhamRepository.findAllSanPham(
                                request.getMa(),
                                request.getTenSanPham(),
                                request.getThuongHieuId(),
                                request.getStatus(),
                                pageable
                        )
                ),
                HttpStatus.OK,
                "Lay danh sach san pham thanh cong"
        );
    }

    @Override
    public ResponseObject<?> taoSanPham(SanPham sanPham) {
        if (sanPham.getMa() == null || sanPham.getMa().trim().isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ma san pham khong duoc de trong");
        }
        if (sanPham.getTenSanPham() == null || sanPham.getTenSanPham().trim().isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ten san pham khong duoc de trong");
        }
        if (sanPham.getThuongHieu() == null || sanPham.getThuongHieu().getId() == null) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Thuong hieu khong duoc de trong");
        }

        Optional<ManHinh> manHinhOpt = manHinhRepository.findById(sanPham.getManHinh().getId());
        Optional<ThuongHieu> thuongHieuOpt = thuongHieuRepository.findById(sanPham.getThuongHieu().getId());
        Optional<Pin> pinOpt = pinRepository.findById(sanPham.getPin().getId());
        Optional<CongKetNoi> congKetNoiOpt = congKetNoiRepository.findById(sanPham.getCongKetNoi().getId());
        Optional<HeDieuHanh> heDieuHanhOpt = heDieuHanhRepository.findById(sanPham.getHeDieuHanh().getId());

        if (manHinhOpt.isEmpty() || thuongHieuOpt.isEmpty() || pinOpt.isEmpty()
                || congKetNoiOpt.isEmpty() || heDieuHanhOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Thong tin lien ket cua san pham khong hop le");
        }

        if (sanPham.getId() != null && !sanPham.getId().isEmpty()) {
            Optional<SanPham> existingOpt = sanPhamRepository.findById(sanPham.getId());
            if (existingOpt.isEmpty()) {
                return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay san pham de cap nhat");
            }

            String ma = Helper.generateCodeFromName(sanPham.getMa()).replace(" ", "");
            Optional<SanPham> byCode = sanPhamRepository.findByMa(ma);
            if (byCode.isPresent() && !byCode.get().getId().equals(sanPham.getId())) {
                return new ResponseObject<>(null, HttpStatus.CONFLICT, "Ma san pham da ton tai");
            }

            SanPham existing = existingOpt.get();
            existing.setMa(ma);
            existing.setTenSanPham(Helper.replaceManySpaceToOneSpace(sanPham.getTenSanPham()));
            existing.setManHinh(manHinhOpt.get());
            existing.setThuongHieu(thuongHieuOpt.get());
            existing.setPin(pinOpt.get());
            existing.setCongKetNoi(congKetNoiOpt.get());
            existing.setHeDieuHanh(heDieuHanhOpt.get());
            sanPhamRepository.save(existing);
            return new ResponseObject<>(existing, HttpStatus.OK, "Cap nhat san pham thanh cong");
        }

        String ma = Helper.generateCodeFromName(sanPham.getMa()).replace(" ", "");
        Optional<SanPham> byCode = sanPhamRepository.findByMa(ma);
        if (byCode.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.CONFLICT, "Ma san pham da ton tai");
        }

        sanPham.setMa(ma);
        sanPham.setTenSanPham(Helper.replaceManySpaceToOneSpace(sanPham.getTenSanPham()));
        sanPham.setManHinh(manHinhOpt.get());
        sanPham.setThuongHieu(thuongHieuOpt.get());
        sanPham.setPin(pinOpt.get());
        sanPham.setCongKetNoi(congKetNoiOpt.get());
        sanPham.setHeDieuHanh(heDieuHanhOpt.get());
        sanPham.setStatus(EntityStatus.ACTIVE);
        SanPham saved = sanPhamRepository.save(sanPham);
        return new ResponseObject<>(saved, HttpStatus.CREATED, "Them san pham thanh cong");
    }

    @Override
    public ResponseObject<?> getDetailSanPham(String id) {
        return new ResponseObject<>(sanPhamRepository.getDetailSanPham(id), HttpStatus.OK, "Lay chi tiet san pham thanh cong");
    }

    @Override
    public ResponseObject<?> deleteSanPham(String id) {
        Optional<SanPham> existing = sanPhamRepository.findById(id);
        if (existing.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay san pham");
        }
        sanPhamRepository.deleteById(id);
        return new ResponseObject<>(id, HttpStatus.OK, "Xoa san pham thanh cong");
    }

    @Override
    public ResponseObject<?> changeStatusSanPham(String id) {
        Optional<SanPham> existing = sanPhamRepository.findById(id);
        if (existing.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay san pham");
        }
        SanPham sanPham = existing.get();
        if (sanPham.getStatus() == EntityStatus.ACTIVE) {
            sanPham.setStatus(EntityStatus.INACTIVE);
        } else {
            sanPham.setStatus(EntityStatus.ACTIVE);
        }
        sanPhamRepository.save(sanPham);
        return new ResponseObject<>(sanPham, HttpStatus.OK, "Thay doi trang thai thanh cong");
    }
}
