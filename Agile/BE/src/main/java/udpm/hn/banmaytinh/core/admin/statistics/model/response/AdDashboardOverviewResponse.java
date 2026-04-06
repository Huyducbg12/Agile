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
public class AdDashboardOverviewResponse {

    private StatisticCard today;

    private StatisticCard week;

    private StatisticCard month;

    private StatisticCard year;

    private Long totalCustomers;

    private Long activeStaff;

    private Long activeVouchers;

    private Long activePromotions;

    private List<TopItemDTO> topSellingProducts;

    private List<LowStockItemDTO> lowStockProducts;

    private List<TopCustomerDTO> topCustomers;

    private List<String> warnings;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatisticCard {

        private BigDecimal revenue;

        private Long totalOrders;

        private Long onlineOrders;

        private Long counterOrders;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopItemDTO {

        private String productId;

        private String productCode;

        private String productName;

        private Long quantitySold;

        private BigDecimal revenue;

        private String image;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LowStockItemDTO {

        private String productDetailId;

        private String productCode;

        private String productName;

        private Integer quantity;

        private BigDecimal price;

        private String image;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopCustomerDTO {

        private String customerId;

        private String customerCode;

        private String customerName;

        private Long totalOrders;

        private BigDecimal totalSpent;
    }
}
