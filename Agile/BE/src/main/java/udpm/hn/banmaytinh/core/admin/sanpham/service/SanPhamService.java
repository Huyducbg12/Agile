package udpm.hn.banmaytinh.core.admin.sanpham.service;

import udpm.hn.banmaytinh.core.admin.sanpham.model.request.SanPhamRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.SanPham;

public interface SanPhamService {

    ResponseObject<?> findAllSanPham(SanPhamRequest request);

    ResponseObject<?> taoSanPham(SanPham sanPham);

    ResponseObject<?> getDetailSanPham(String id);

    ResponseObject<?> deleteSanPham(String id);

    ResponseObject<?> changeStatusSanPham(String id);
}
