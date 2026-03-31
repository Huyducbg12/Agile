package udpm.hn.banmaytinh.core.admin.thuonghieu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.thuonghieu.model.request.ThuongHieuDTO;
import udpm.hn.banmaytinh.core.admin.thuonghieu.model.request.ThuongHieuRequest;
import udpm.hn.banmaytinh.core.admin.thuonghieu.service.ThuongHieuService;
import udpm.hn.banmaytinh.entity.ThuongHieu;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.repository.ThuongHieuRepository;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_THUONG_HIEU)
public class ThuongHieuController {

    private final ThuongHieuRepository thuongHieuRepository;
    private final ThuongHieuService thuongHieuService;

    @GetMapping
    public ResponseEntity<?> getAllThuongHieu() {
        return Helper.createResponseEntity(
                udpm.hn.banmaytinh.core.common.base.ResponseObject.successForward(
                        thuongHieuRepository.findAll(),
                        "Lay danh sach thuong hieu thanh cong"
                )
        );
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllThuongHieu(@ModelAttribute ThuongHieuRequest request) {
        return Helper.createResponseEntity(thuongHieuService.findAllThuongHieu(request));
    }

    @PostMapping("/add-update")
    public ResponseEntity<?> addThuongHieu(@RequestBody ThuongHieuDTO dto) {
        ThuongHieu thuongHieu = new ThuongHieu();
        if (dto.getId() != null && !dto.getId().isEmpty()) {
            thuongHieu.setId(dto.getId());
        }
        thuongHieu.setMaThuongHieu(dto.getMaThuongHieu());
        thuongHieu.setTenThuongHieu(dto.getTenThuongHieu());
        return Helper.createResponseEntity(thuongHieuService.taoThuongHieu(thuongHieu));
    }

    @PostMapping("/detail/{id}")
    public ResponseEntity<?> detail(@PathVariable String id) {
        return Helper.createResponseEntity(thuongHieuService.getDetailThuongHieu(id));
    }

    @PostMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        return Helper.createResponseEntity(thuongHieuService.deleteThuongHieu(id));
    }

    @PostMapping("/change-status/{id}")
    public ResponseEntity<?> changeStatus(@PathVariable String id) {
        return Helper.createResponseEntity(thuongHieuService.changeStatusThuongHieu(id));
    }
}
