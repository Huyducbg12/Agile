package udpm.hn.banmaytinh.core.admin.statistics.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.statistics.model.response.AdChartResponse;
import udpm.hn.banmaytinh.core.admin.statistics.model.response.AdDashboardOverviewResponse;
import udpm.hn.banmaytinh.core.admin.statistics.model.response.AdRevenueChartResponse;
import udpm.hn.banmaytinh.core.admin.statistics.service.AdStatisticsService;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_PREFIX_STATISTICS)
public class AdStatisticsController {

    private final AdStatisticsService statisticsService;

    @GetMapping("/overview")
    public ResponseEntity<?> getOverview() {
        return Helper.createResponseEntity(new ResponseObject<>(
                statisticsService.getDashboardOverview(),
                HttpStatus.OK,
                "Lay du lieu tong quan dashboard thanh cong"
        ));
    }

    @GetMapping("/chart/revenue")
    public ResponseEntity<?> getRevenueChart(@RequestParam(defaultValue = "week") String type) {
        return Helper.createResponseEntity(new ResponseObject<>(
                statisticsService.getRevenueChart(type),
                HttpStatus.OK,
                "Lay du lieu bieu do doanh thu thanh cong"
        ));
    }

    @GetMapping("/chart/orders")
    public ResponseEntity<?> getOrderChart(@RequestParam(defaultValue = "week") String type) {
        List<AdChartResponse> data = statisticsService.getOrderChart(type);
        return Helper.createResponseEntity(new ResponseObject<>(
                data,
                HttpStatus.OK,
                "Lay du lieu bieu do don hang thanh cong"
        ));
    }
}
