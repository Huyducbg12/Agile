package udpm.hn.banmaytinh.core.admin.phieugiamgia.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.phieugiamgia.model.request.PhieuGiamGiaDTO;
import udpm.hn.banmaytinh.core.admin.phieugiamgia.model.request.PhieuGiamGiaRequest;
import udpm.hn.banmaytinh.core.admin.phieugiamgia.service.PhieuGiamGiaService;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.repository.PhieuGiamGiaRepository;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_PHIEU_GIAM_GIA)
public class PhieuGiamGiaController {

    private final PhieuGiamGiaRepository phieuGiamGiaRepository;
    private final PhieuGiamGiaService phieuGiamGiaService;

    @GetMapping
    public ResponseEntity<?> getAllPhieuGiamGia() {
        return Helper.createResponseEntity(
                udpm.hn.banmaytinh.core.common.base.ResponseObject.successForward(
                        phieuGiamGiaRepository.findAll(),
                        "Lay danh sach phieu giam gia thanh cong"
                )
        );
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllPhieuGiamGia(@ModelAttribute PhieuGiamGiaRequest request) {
        return Helper.createResponseEntity(phieuGiamGiaService.findAllPhieuGiamGia(request));
    }

    @PostMapping("/add-update")
    public ResponseEntity<?> addPhieuGiamGia(@RequestBody PhieuGiamGiaDTO dto) {
        PhieuGiamGia phieuGiamGia = new PhieuGiamGia();
        if (dto.getId() != null && !dto.getId().isEmpty()) {
            phieuGiamGia.setId(dto.getId());
        }
        phieuGiamGia.setMaPhieuGiamGia(dto.getMaPhieuGiamGia());
        phieuGiamGia.setTenPhieu(dto.getTenPhieu());
        phieuGiamGia.setLoaiPhieu(dto.getLoaiPhieu());
        phieuGiamGia.setPhanTramGiamGia(dto.getPhanTramGiamGia());
        phieuGiamGia.setSoTienGiam(dto.getSoTienGiam());
        phieuGiamGia.setGiamToiDa(dto.getGiamToiDa());
        phieuGiamGia.setNgayBatDau(dto.getNgayBatDau());
        phieuGiamGia.setNgayKetThuc(dto.getNgayKetThuc());
        phieuGiamGia.setGhiChu(dto.getGhiChu());
        return Helper.createResponseEntity(phieuGiamGiaService.taoPhieuGiamGia(phieuGiamGia));
    }

    @PostMapping("/detail/{id}")
    public ResponseEntity<?> detail(@PathVariable String id) {
        return Helper.createResponseEntity(phieuGiamGiaService.getDetailPhieuGiamGia(id));
    }

    @PostMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        return Helper.createResponseEntity(phieuGiamGiaService.deletePhieuGiamGia(id));
    }

    @PostMapping("/change-status/{id}")
    public ResponseEntity<?> changeStatus(@PathVariable String id) {
        return Helper.createResponseEntity(phieuGiamGiaService.changeStatusPhieuGiamGia(id));
    }
}
