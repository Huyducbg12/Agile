package udpm.hn.banmaytinh.core.admin.inventory.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
public class AdInventoryRequest extends PageableRequest {

    private String keyword;

    private String productId;

    private Integer status;

    private Integer lowStockOnly;

    private Integer lowStockThreshold = 5;
}
