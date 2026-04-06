package udpm.hn.banmaytinh.core.admin.voucher.voucher.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;
import udpm.hn.banmaytinh.infrastructure.constant.TargetType;
import udpm.hn.banmaytinh.infrastructure.constant.TypeVoucher;

import java.time.LocalDateTime;

@Getter
@Setter
public class AdVoucherRequest extends PageableRequest {

    private TypeVoucher typeVoucher;

    private TargetType targetType;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private Integer status;

    private String period;

    private LocalDateTime now = LocalDateTime.now();
}
