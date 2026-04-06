package udpm.hn.banmaytinh.core.admin.phieugiamgia.service;

import udpm.hn.banmaytinh.core.admin.phieugiamgia.model.request.PhieuGiamGiaRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;

public interface PhieuGiamGiaService {

    ResponseObject<?> findAllPhieuGiamGia(PhieuGiamGiaRequest request);

    ResponseObject<?> taoPhieuGiamGia(PhieuGiamGia phieuGiamGia);

    ResponseObject<?> getDetailPhieuGiamGia(String id);

    ResponseObject<?> deletePhieuGiamGia(String id);

    ResponseObject<?> changeStatusPhieuGiamGia(String id);
}
