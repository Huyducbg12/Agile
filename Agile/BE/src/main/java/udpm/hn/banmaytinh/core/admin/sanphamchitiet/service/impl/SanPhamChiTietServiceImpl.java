package udpm.hn.banmaytinh.core.admin.sanphamchitiet.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.request.SanPhamChiTietRequest;
import udpm.hn.banmaytinh.core.admin.sanphamchitiet.repository.ADSanPhamChiTietRepository;
import udpm.hn.banmaytinh.core.admin.sanphamchitiet.service.SanPhamChiTietService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.AnhSanPham;
import udpm.hn.banmaytinh.entity.ChatLieu;
import udpm.hn.banmaytinh.entity.Cpu;
import udpm.hn.banmaytinh.entity.Gpu;
import udpm.hn.banmaytinh.entity.Imei;
import udpm.hn.banmaytinh.entity.MauSac;
import udpm.hn.banmaytinh.entity.OCung;
import udpm.hn.banmaytinh.entity.Ram;
import udpm.hn.banmaytinh.entity.SanPham;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.AnhSanPhamRepository;
import udpm.hn.banmaytinh.repository.ChatLieuRepository;
import udpm.hn.banmaytinh.repository.CpuRepository;
import udpm.hn.banmaytinh.repository.GpuRepository;
import udpm.hn.banmaytinh.repository.ImeiRepository;
import udpm.hn.banmaytinh.repository.MauSacRepository;
import udpm.hn.banmaytinh.repository.OCungRepository;
import udpm.hn.banmaytinh.repository.RamRepository;
import udpm.hn.banmaytinh.repository.SanPhamRepository;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SanPhamChiTietServiceImpl implements SanPhamChiTietService {

    private final ADSanPhamChiTietRepository sanPhamChiTietRepository;
    private final SanPhamRepository sanPhamRepository;
    private final ImeiRepository imeiRepository;
    private final AnhSanPhamRepository anhSanPhamRepository;
    private final MauSacRepository mauSacRepository;
    private final RamRepository ramRepository;
    private final OCungRepository oCungRepository;
    private final ChatLieuRepository chatLieuRepository;
    private final GpuRepository gpuRepository;
    private final CpuRepository cpuRepository;

    @Override
    public ResponseObject<?> findAllSanPhamChiTiet(SanPhamChiTietRequest request) {
        Pageable pageable = Helper.createPageableWithoutSort(request);
        return new ResponseObject<>(
                PageableObject.of(
                        sanPhamChiTietRepository.findAllSanPhamChiTiet(
                                request.getMa(),
                                request.getSanPhamId(),
                                request.getStatus(),
                                pageable
                        )
                ),
                HttpStatus.OK,
                "Lay danh sach san pham chi tiet thanh cong"
        );
    }

    @Override
    public ResponseObject<?> taoSanPhamChiTiet(SanPhamChiTiet sanPhamChiTiet) {
        if (sanPhamChiTiet.getMa() == null || sanPhamChiTiet.getMa().trim().isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ma san pham chi tiet khong duoc de trong");
        }
        if (sanPhamChiTiet.getGiaBan() == null) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Gia ban khong duoc de trong");
        }
        if (sanPhamChiTiet.getSoLuong() != null && sanPhamChiTiet.getSoLuong() < 0) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "So luong khong hop le");
        }

        Optional<SanPham> sanPhamOpt = sanPhamRepository.findById(sanPhamChiTiet.getSanPham().getId());
        Optional<Imei> imeiOpt = Optional.empty();
        if (sanPhamChiTiet.getImei() != null && sanPhamChiTiet.getImei().getId() != null && !sanPhamChiTiet.getImei().getId().isBlank()) {
            imeiOpt = imeiRepository.findById(sanPhamChiTiet.getImei().getId());
        }
        Optional<AnhSanPham> anhSanPhamOpt = anhSanPhamRepository.findById(sanPhamChiTiet.getAnhSanPham().getId());
        Optional<MauSac> mauSacOpt = mauSacRepository.findById(sanPhamChiTiet.getMauSac().getId());
        Optional<Ram> ramOpt = ramRepository.findById(sanPhamChiTiet.getRam().getId());
        Optional<OCung> oCungOpt = oCungRepository.findById(sanPhamChiTiet.getOCung().getId());
        Optional<ChatLieu> chatLieuOpt = chatLieuRepository.findById(sanPhamChiTiet.getChatLieu().getId());
        Optional<Gpu> gpuOpt = gpuRepository.findById(sanPhamChiTiet.getGpu().getId());
        Optional<Cpu> cpuOpt = cpuRepository.findById(sanPhamChiTiet.getCpu().getId());

        if (sanPhamOpt.isEmpty() || anhSanPhamOpt.isEmpty() || mauSacOpt.isEmpty()
                || ramOpt.isEmpty() || oCungOpt.isEmpty() || chatLieuOpt.isEmpty() || gpuOpt.isEmpty() || cpuOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Thong tin lien ket cua san pham chi tiet khong hop le");
        }

        if (sanPhamChiTiet.getId() != null && !sanPhamChiTiet.getId().isEmpty()) {
            Optional<SanPhamChiTiet> existingOpt = sanPhamChiTietRepository.findById(sanPhamChiTiet.getId());
            if (existingOpt.isEmpty()) {
                return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay san pham chi tiet de cap nhat");
            }

            String ma = Helper.generateCodeFromName(sanPhamChiTiet.getMa()).replace(" ", "");
            Optional<SanPhamChiTiet> byCode = sanPhamChiTietRepository.findByMa(ma);
            if (byCode.isPresent() && !byCode.get().getId().equals(sanPhamChiTiet.getId())) {
                return new ResponseObject<>(null, HttpStatus.CONFLICT, "Ma san pham chi tiet da ton tai");
            }

            SanPhamChiTiet existing = existingOpt.get();
            existing.setMa(ma);
            existing.setSanPham(sanPhamOpt.get());
            existing.setImei(imeiOpt.orElse(existing.getImei()));
            existing.setAnhSanPham(anhSanPhamOpt.get());
            existing.setMauSac(mauSacOpt.get());
            existing.setRam(ramOpt.get());
            existing.setOCung(oCungOpt.get());
            existing.setChatLieu(chatLieuOpt.get());
            existing.setGpu(gpuOpt.get());
            existing.setCpu(cpuOpt.get());
            existing.setGiaBan(sanPhamChiTiet.getGiaBan());
            existing.setSoLuong(sanPhamChiTiet.getSoLuong());
            existing.setGhiChu(sanPhamChiTiet.getGhiChu());
            SanPhamChiTiet saved = sanPhamChiTietRepository.save(existing);
            attachImeiToProductDetail(imeiOpt.orElse(null), saved);
            return new ResponseObject<>(saved, HttpStatus.OK, "Cap nhat san pham chi tiet thanh cong");
        }

        String ma = Helper.generateCodeFromName(sanPhamChiTiet.getMa()).replace(" ", "");
        Optional<SanPhamChiTiet> byCode = sanPhamChiTietRepository.findByMa(ma);
        if (byCode.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.CONFLICT, "Ma san pham chi tiet da ton tai");
        }

        sanPhamChiTiet.setMa(ma);
        sanPhamChiTiet.setSanPham(sanPhamOpt.get());
        sanPhamChiTiet.setImei(imeiOpt.orElse(null));
        sanPhamChiTiet.setAnhSanPham(anhSanPhamOpt.get());
        sanPhamChiTiet.setMauSac(mauSacOpt.get());
        sanPhamChiTiet.setRam(ramOpt.get());
        sanPhamChiTiet.setOCung(oCungOpt.get());
        sanPhamChiTiet.setChatLieu(chatLieuOpt.get());
        sanPhamChiTiet.setGpu(gpuOpt.get());
        sanPhamChiTiet.setCpu(cpuOpt.get());
        sanPhamChiTiet.setStatus(EntityStatus.ACTIVE);
        SanPhamChiTiet saved = sanPhamChiTietRepository.save(sanPhamChiTiet);
        attachImeiToProductDetail(imeiOpt.orElse(null), saved);
        return new ResponseObject<>(saved, HttpStatus.CREATED, "Them san pham chi tiet thanh cong");
    }

    @Override
    public ResponseObject<?> getDetailSanPhamChiTiet(String id) {
        return new ResponseObject<>(sanPhamChiTietRepository.getDetailSanPhamChiTiet(id), HttpStatus.OK, "Lay chi tiet san pham chi tiet thanh cong");
    }

    @Override
    public ResponseObject<?> deleteSanPhamChiTiet(String id) {
        Optional<SanPhamChiTiet> existing = sanPhamChiTietRepository.findById(id);
        if (existing.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay san pham chi tiet");
        }
        sanPhamChiTietRepository.deleteById(id);
        return new ResponseObject<>(id, HttpStatus.OK, "Xoa san pham chi tiet thanh cong");
    }

    @Override
    public ResponseObject<?> changeStatusSanPhamChiTiet(String id) {
        Optional<SanPhamChiTiet> existing = sanPhamChiTietRepository.findById(id);
        if (existing.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khong tim thay san pham chi tiet");
        }
        SanPhamChiTiet sanPhamChiTiet = existing.get();
        if (sanPhamChiTiet.getStatus() == EntityStatus.ACTIVE) {
            sanPhamChiTiet.setStatus(EntityStatus.INACTIVE);
        } else {
            sanPhamChiTiet.setStatus(EntityStatus.ACTIVE);
        }
        sanPhamChiTietRepository.save(sanPhamChiTiet);
        return new ResponseObject<>(sanPhamChiTiet, HttpStatus.OK, "Thay doi trang thai thanh cong");
    }

    private void attachImeiToProductDetail(Imei imei, SanPhamChiTiet sanPhamChiTiet) {
        if (imei == null || sanPhamChiTiet == null || sanPhamChiTiet.getId() == null) {
            return;
        }

        imei.setSanPhamChiTiet(sanPhamChiTiet);
        imeiRepository.save(imei);
        long imeiCount = imeiRepository.countBySanPhamChiTiet_IdAndStatus(sanPhamChiTiet.getId(), EntityStatus.ACTIVE);
        sanPhamChiTiet.setSoLuong((int) imeiCount);
        sanPhamChiTiet.setImei(imeiRepository.findFirstBySanPhamChiTiet_IdAndStatusOrderByCreatedDateAsc(sanPhamChiTiet.getId(), EntityStatus.ACTIVE).orElse(imei));
        sanPhamChiTietRepository.save(sanPhamChiTiet);
    }
}
