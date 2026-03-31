package udpm.hn.banmaytinh.core.admin.statistics.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdRevenueChartResponse {

    private String type;

    private List<String> labels;

    private List<BigDecimal> currentData;

    private BigDecimal totalRevenue;

    private Long totalOrders;
}
