package udpm.hn.banmaytinh.core.admin.statistics.service;

import udpm.hn.banmaytinh.core.admin.statistics.model.response.AdChartResponse;
import udpm.hn.banmaytinh.core.admin.statistics.model.response.AdDashboardOverviewResponse;
import udpm.hn.banmaytinh.core.admin.statistics.model.response.AdRevenueChartResponse;

import java.util.List;

public interface AdStatisticsService {

    AdDashboardOverviewResponse getDashboardOverview();

    AdRevenueChartResponse getRevenueChart(String type);

    List<AdChartResponse> getOrderChart(String type);
}
