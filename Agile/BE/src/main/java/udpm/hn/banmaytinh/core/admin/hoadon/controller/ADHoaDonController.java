package udpm.hn.banmaytinh.core.admin.hoadon.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.hoadon.model.request.ADHoaDonDetailRequest;
import udpm.hn.banmaytinh.core.admin.hoadon.model.request.ADHoaDonSearchRequest;
import udpm.hn.banmaytinh.core.admin.hoadon.service.ADHoaDonService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_HOA_DON)
public class ADHoaDonController {

    private final ADHoaDonService hoaDonService;

    @GetMapping
    public ResponseEntity<?> getAll(@ModelAttribute ADHoaDonSearchRequest request) {
        return Helper.createResponseEntity(hoaDonService.getAllHoaDon(request));
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllDetails(@ModelAttribute ADHoaDonDetailRequest request) {
        return Helper.createResponseEntity(hoaDonService.getAllHoaDonCT(request));
    }
}
