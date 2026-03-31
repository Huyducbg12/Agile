package udpm.hn.banmaytinh.core.admin.sanpham.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.sanpham.model.request.SanPhamDTO;
import udpm.hn.banmaytinh.core.admin.sanpham.model.request.SanPhamRequest;
import udpm.hn.banmaytinh.core.admin.sanpham.service.SanPhamService;
import udpm.hn.banmaytinh.entity.CongKetNoi;
import udpm.hn.banmaytinh.entity.HeDieuHanh;
import udpm.hn.banmaytinh.entity.ManHinh;
import udpm.hn.banmaytinh.entity.Pin;
import udpm.hn.banmaytinh.entity.SanPham;
import udpm.hn.banmaytinh.entity.ThuongHieu;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.repository.SanPhamRepository;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_SAN_PHAM)
public class SanPhamController {

    private final SanPhamRepository sanPhamRepository;
    private final SanPhamService sanPhamService;

    @GetMapping
    public ResponseEntity<?> getAllSanPham() {
        return Helper.createResponseEntity(
                udpm.hn.banmaytinh.core.common.base.ResponseObject.successForward(
                        sanPhamRepository.findAll(),
                        "Lay danh sach san pham thanh cong"
                )
        );
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllSanPham(@ModelAttribute SanPhamRequest request) {
        return Helper.createResponseEntity(sanPhamService.findAllSanPham(request));
    }

    @PostMapping("/add-update")
    public ResponseEntity<?> addSanPham(@RequestBody SanPhamDTO dto) {
        SanPham sanPham = new SanPham();
        if (dto.getId() != null && !dto.getId().isEmpty()) {
            sanPham.setId(dto.getId());
        }

        sanPham.setMa(dto.getMa());
        sanPham.setTenSanPham(dto.getTenSanPham());

        ManHinh manHinh = new ManHinh();
        manHinh.setId(dto.getManHinhId());
        sanPham.setManHinh(manHinh);

        ThuongHieu thuongHieu = new ThuongHieu();
        thuongHieu.setId(dto.getThuongHieuId());
        sanPham.setThuongHieu(thuongHieu);

        Pin pin = new Pin();
        pin.setId(dto.getPinId());
        sanPham.setPin(pin);

        CongKetNoi congKetNoi = new CongKetNoi();
        congKetNoi.setId(dto.getCongKetNoiId());
        sanPham.setCongKetNoi(congKetNoi);

        HeDieuHanh heDieuHanh = new HeDieuHanh();
        heDieuHanh.setId(dto.getHeDieuHanhId());
        sanPham.setHeDieuHanh(heDieuHanh);

        return Helper.createResponseEntity(sanPhamService.taoSanPham(sanPham));
    }

    @PostMapping("/detail/{id}")
    public ResponseEntity<?> detail(@PathVariable String id) {
        return Helper.createResponseEntity(sanPhamService.getDetailSanPham(id));
    }

    @PostMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        return Helper.createResponseEntity(sanPhamService.deleteSanPham(id));
    }

    @PostMapping("/change-status/{id}")
    public ResponseEntity<?> changeStatus(@PathVariable String id) {
        return Helper.createResponseEntity(sanPhamService.changeStatusSanPham(id));
    }
}
