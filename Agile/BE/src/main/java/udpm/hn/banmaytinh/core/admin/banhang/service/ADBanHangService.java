package udpm.hn.banmaytinh.core.admin.banhang.service;

import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangAddProductRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangApplyVoucherRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangAssignCustomerRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangCancelRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangCheckoutRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangCreateHoaDonRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangProductRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangUpdateProductRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface ADBanHangService {

    ResponseObject<?> getDraftInvoices();

    ResponseObject<?> getProducts(ADBanHangProductRequest request);

    ResponseObject<?> createHoaDon(ADBanHangCreateHoaDonRequest request);

    ResponseObject<?> getInvoiceDetail(String id);

    ResponseObject<?> addProduct(String hoaDonId, ADBanHangAddProductRequest request);

    ResponseObject<?> updateProductQuantity(String hoaDonChiTietId, ADBanHangUpdateProductRequest request);

    ResponseObject<?> removeProduct(String hoaDonChiTietId);

    ResponseObject<?> assignCustomer(String hoaDonId, ADBanHangAssignCustomerRequest request);

    ResponseObject<?> clearCustomer(String hoaDonId);

    ResponseObject<?> getApplicableVouchers(String hoaDonId);

    ResponseObject<?> applyVoucher(String hoaDonId, ADBanHangApplyVoucherRequest request);

    ResponseObject<?> clearVoucher(String hoaDonId);

    ResponseObject<?> checkout(String hoaDonId, ADBanHangCheckoutRequest request);

    ResponseObject<?> cancel(String hoaDonId, ADBanHangCancelRequest request);
}
