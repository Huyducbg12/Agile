package udpm.hn.banmaytinh.core.admin.sanphamchitiet.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.request.SanPhamChiTietDTO;
import udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.request.SanPhamChiTietRequest;
import udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.response.SanPhamChiTietImeiResponse;
import udpm.hn.banmaytinh.core.admin.sanphamchitiet.service.SanPhamChiTietService;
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
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.repository.ImeiRepository;
import udpm.hn.banmaytinh.repository.SanPhamChiTietRepository;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_SAN_PHAM_CHI_TIET)
public class SanPhamChiTietController {

    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final ImeiRepository imeiRepository;
    private final SanPhamChiTietService sanPhamChiTietService;

    @GetMapping
    public ResponseEntity<?> getAllSanPhamChiTiet() {
        return Helper.createResponseEntity(
                udpm.hn.banmaytinh.core.common.base.ResponseObject.successForward(
                        sanPhamChiTietRepository.findAll(),
                        "Lay danh sach san pham chi tiet thanh cong"
                )
        );
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllSanPhamChiTiet(@ModelAttribute SanPhamChiTietRequest request) {
        return Helper.createResponseEntity(sanPhamChiTietService.findAllSanPhamChiTiet(request));
    }

    @PostMapping("/add-update")
    public ResponseEntity<?> addSanPhamChiTiet(@RequestBody SanPhamChiTietDTO dto) {
        SanPhamChiTiet sanPhamChiTiet = new SanPhamChiTiet();
        if (dto.getId() != null && !dto.getId().isEmpty()) {
            sanPhamChiTiet.setId(dto.getId());
        }
        sanPhamChiTiet.setMa(dto.getMa());
        sanPhamChiTiet.setGiaBan(dto.getGiaBan());
        sanPhamChiTiet.setSoLuong(dto.getSoLuong());
        sanPhamChiTiet.setGhiChu(dto.getGhiChu());

        SanPham sanPham = new SanPham();
        sanPham.setId(dto.getSanPhamId());
        sanPhamChiTiet.setSanPham(sanPham);

        if (dto.getImeiId() != null && !dto.getImeiId().isBlank()) {
            Imei imei = new Imei();
            imei.setId(dto.getImeiId());
            sanPhamChiTiet.setImei(imei);
        }

        AnhSanPham anhSanPham = new AnhSanPham();
        anhSanPham.setId(dto.getAnhSanPhamId());
        sanPhamChiTiet.setAnhSanPham(anhSanPham);

        MauSac mauSac = new MauSac();
        mauSac.setId(dto.getMauSacId());
        sanPhamChiTiet.setMauSac(mauSac);

        Ram ram = new Ram();
        ram.setId(dto.getRamId());
        sanPhamChiTiet.setRam(ram);

        OCung oCung = new OCung();
        oCung.setId(dto.getOCungId());
        sanPhamChiTiet.setOCung(oCung);

        ChatLieu chatLieu = new ChatLieu();
        chatLieu.setId(dto.getChatLieuId());
        sanPhamChiTiet.setChatLieu(chatLieu);

        Gpu gpu = new Gpu();
        gpu.setId(dto.getGpuId());
        sanPhamChiTiet.setGpu(gpu);

        Cpu cpu = new Cpu();
        cpu.setId(dto.getCpuId());
        sanPhamChiTiet.setCpu(cpu);

        return Helper.createResponseEntity(sanPhamChiTietService.taoSanPhamChiTiet(sanPhamChiTiet));
    }

    @PostMapping("/detail/{id}")
    public ResponseEntity<?> detail(@PathVariable String id) {
        return Helper.createResponseEntity(sanPhamChiTietService.getDetailSanPhamChiTiet(id));
    }

    @GetMapping("/{id}/imeis")
    public ResponseEntity<?> getImeiByProductDetail(@PathVariable String id) {
        List<SanPhamChiTietImeiResponse> data = imeiRepository.findAllBySanPhamChiTiet_IdAndStatus(id, EntityStatus.ACTIVE)
                .stream()
                .map(imei -> SanPhamChiTietImeiResponse.builder()
                        .id(imei.getId())
                        .ma(imei.getMa())
                        .imei(imei.getImei())
                        .status(imei.getStatus() == null ? null : imei.getStatus().ordinal())
                        .createdDate(imei.getCreatedDate())
                        .build())
                .toList();

        return Helper.createResponseEntity(
                udpm.hn.banmaytinh.core.common.base.ResponseObject.successForward(
                        data,
                        "Lay danh sach IMEI theo san pham chi tiet thanh cong"
                )
        );
    }

    @PostMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        return Helper.createResponseEntity(sanPhamChiTietService.deleteSanPhamChiTiet(id));
    }

    @PostMapping("/change-status/{id}")
    public ResponseEntity<?> changeStatus(@PathVariable String id) {
        return Helper.createResponseEntity(sanPhamChiTietService.changeStatusSanPhamChiTiet(id));
    }
}
