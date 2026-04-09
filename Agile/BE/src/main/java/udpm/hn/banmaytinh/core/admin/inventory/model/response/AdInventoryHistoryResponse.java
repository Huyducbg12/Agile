package udpm.hn.banmaytinh.core.admin.inventory.model.response;

import udpm.hn.banmaytinh.infrastructure.constant.InventoryChangeType;

import java.time.LocalDateTime;

public interface AdInventoryHistoryResponse {

    String getId();

    String getHistoryCode();

    String getProductDetailId();

    String getProductDetailCode();

    String getProductName();

    InventoryChangeType getChangeType();

    Integer getBeforeQuantity();

    Integer getChangeQuantity();

    Integer getAfterQuantity();

    String getReason();

    String getReferenceCode();

    String getNote();

    String getActorName();

    LocalDateTime getActionTime();
}
