package udpm.hn.banmaytinh.core.admin.voucher.voucher.service;

import org.springframework.data.domain.Pageable;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.model.request.AdVoucherCreateUpdateRequest;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.model.request.AdVoucherRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

import java.util.List;

public interface AdVoucherService {

    ResponseObject<?> getVouchers(AdVoucherRequest request);

    ResponseObject<?> getVoucherById(String id);

    ResponseObject<?> changeStatusVoucherToStart(String id);

    ResponseObject<?> changeStatusVoucherToEnd(String id);

    ResponseObject<?> changeStatusVoucher(String id);

    ResponseObject<?> create(AdVoucherCreateUpdateRequest request);

    ResponseObject<?> update(String id, AdVoucherCreateUpdateRequest request);

    ResponseObject<?> deleteById(String id);

    ResponseObject<?> deleteAllByIds(List<String> ids);

    ResponseObject<?> getCustomersOfVoucher(String voucherId, boolean onlyUsed, Pageable pageable);
}
