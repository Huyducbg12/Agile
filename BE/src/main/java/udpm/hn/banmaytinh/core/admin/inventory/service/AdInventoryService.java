package udpm.hn.banmaytinh.core.admin.inventory.service;

import udpm.hn.banmaytinh.core.admin.inventory.model.request.AdInventoryHistoryRequest;
import udpm.hn.banmaytinh.core.admin.inventory.model.request.AdInventoryRequest;
import udpm.hn.banmaytinh.core.admin.inventory.model.request.AdInventoryTransactionRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface AdInventoryService {

    ResponseObject<?> getInventoryPage(AdInventoryRequest request);

    ResponseObject<?> getInventoryHistoryPage(AdInventoryHistoryRequest request);

    ResponseObject<?> importStock(AdInventoryTransactionRequest request);

    ResponseObject<?> exportStock(AdInventoryTransactionRequest request);

    ResponseObject<?> adjustStock(AdInventoryTransactionRequest request);
}
