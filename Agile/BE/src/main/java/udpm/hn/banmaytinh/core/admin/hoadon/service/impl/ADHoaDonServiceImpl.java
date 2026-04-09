package udpm.hn.banmaytinh.core.admin.hoadon.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.hoadon.model.request.ADHoaDonDetailRequest;
import udpm.hn.banmaytinh.core.admin.hoadon.model.request.ADHoaDonSearchRequest;
import udpm.hn.banmaytinh.core.admin.hoadon.repository.ADHoaDonChiTietRepository;
import udpm.hn.banmaytinh.core.admin.hoadon.repository.ADHoaDonRepository;
import udpm.hn.banmaytinh.core.admin.hoadon.service.ADHoaDonService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.utils.Helper;

@Service
@RequiredArgsConstructor
public class ADHoaDonServiceImpl implements ADHoaDonService {

    private final ADHoaDonRepository hoaDonRepository;
    private final ADHoaDonChiTietRepository hoaDonChiTietRepository;

    @Override
    public ResponseObject<?> getAllHoaDon(ADHoaDonSearchRequest request) {
        return new ResponseObject<>(
                PageableObject.of(hoaDonRepository.getAllHoaDon(Helper.createPageableWithoutSort(request), request)),
                HttpStatus.OK,
                "Lay danh sach hoa don thanh cong"
        );
    }

    @Override
    public ResponseObject<?> getAllHoaDonCT(ADHoaDonDetailRequest request) {
        String idHoaDon = request.getIdHoaDon();
        if ((idHoaDon == null || idHoaDon.isBlank()) && request.getMaHoaDon() != null && !request.getMaHoaDon().isBlank()) {
            idHoaDon = hoaDonRepository.findByMaHoaDon(request.getMaHoaDon()).map(item -> item.getId()).orElse(null);
        }

        return new ResponseObject<>(
                PageableObject.of(hoaDonChiTietRepository.getHoaDonChiTiet(idHoaDon, Helper.createPageableWithoutSort(request))),
                HttpStatus.OK,
                "Lay danh sach chi tiet hoa don thanh cong"
        );
    }
}
