package udpm.hn.banmaytinh.core.admin.thuonghieu.service;

import udpm.hn.banmaytinh.core.admin.thuonghieu.model.request.ThuongHieuRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.ThuongHieu;

public interface ThuongHieuService {

    ResponseObject<?> findAllThuongHieu(ThuongHieuRequest request);

    ResponseObject<?> taoThuongHieu(ThuongHieu thuongHieu);

    ResponseObject<?> getDetailThuongHieu(String id);

    ResponseObject<?> deleteThuongHieu(String id);

    ResponseObject<?> changeStatusThuongHieu(String id);
}
