package udpm.hn.banmaytinh.core.admin.inventory.model.response;

import java.math.BigDecimal;

public interface AdInventoryResponse {

    String getId();

    String getProductCode();

    String getProductName();

    String getProductDetailCode();

    String getImage();

    String getColorName();

    String getRamName();

    String getStorageName();

    String getCpuName();

    String getGpuName();

    BigDecimal getPrice();

    Integer getQuantity();

    Integer getStatus();

    Long getLastModifiedDate();
}
