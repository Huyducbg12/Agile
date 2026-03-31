package udpm.hn.banmaytinh.core.admin.hoadon.service;

import udpm.hn.banmaytinh.core.admin.hoadon.model.request.ADHoaDonDetailRequest;
import udpm.hn.banmaytinh.core.admin.hoadon.model.request.ADHoaDonSearchRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface ADHoaDonService {

    ResponseObject<?> getAllHoaDon(ADHoaDonSearchRequest request);

    ResponseObject<?> getAllHoaDonCT(ADHoaDonDetailRequest request);
}
