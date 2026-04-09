package udpm.hn.banmaytinh.core.admin.sanphamchitiet.service;

import udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.request.SanPhamChiTietRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;

public interface SanPhamChiTietService {

    ResponseObject<?> findAllSanPhamChiTiet(SanPhamChiTietRequest request);

    ResponseObject<?> taoSanPhamChiTiet(SanPhamChiTiet sanPhamChiTiet);

    ResponseObject<?> getDetailSanPhamChiTiet(String id);

    ResponseObject<?> deleteSanPhamChiTiet(String id);

    ResponseObject<?> changeStatusSanPhamChiTiet(String id);
}
