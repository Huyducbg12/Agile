package udpm.hn.banmaytinh.core.admin.statistics.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.statistics.model.response.AdChartResponse;
import udpm.hn.banmaytinh.core.admin.statistics.model.response.AdDashboardOverviewResponse;
import udpm.hn.banmaytinh.core.admin.statistics.model.response.AdRevenueChartResponse;
import udpm.hn.banmaytinh.core.admin.statistics.service.AdStatisticsService;
import udpm.hn.banmaytinh.entity.HoaDon;
import udpm.hn.banmaytinh.entity.HoaDonChiTiet;
import udpm.hn.banmaytinh.entity.KhachHang;
import udpm.hn.banmaytinh.entity.SanPham;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.DotGiamGiaRepository;
import udpm.hn.banmaytinh.repository.HoaDonChiTietRepository;
import udpm.hn.banmaytinh.repository.HoaDonRepository;
import udpm.hn.banmaytinh.repository.KhachHangRepository;
import udpm.hn.banmaytinh.repository.NhanVienRepository;
import udpm.hn.banmaytinh.repository.PhieuGiamGiaRepository;
import udpm.hn.banmaytinh.repository.SanPhamChiTietRepository;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AdStatisticsServiceImpl implements AdStatisticsService {

    private static final int LOW_STOCK_THRESHOLD = 5;

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final KhachHangRepository khachHangRepository;
    private final NhanVienRepository nhanVienRepository;
    private final PhieuGiamGiaRepository phieuGiamGiaRepository;
    private final DotGiamGiaRepository dotGiamGiaRepository;

    @Override
    public AdDashboardOverviewResponse getDashboardOverview() {
        LocalDateTime now = LocalDateTime.now();

        DateRange todayRange = new DateRange(now.toLocalDate().atStartOfDay(), now);
        DateRange weekRange = new DateRange(now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toLocalDate().atStartOfDay(), now);
        DateRange monthRange = new DateRange(YearMonth.from(now).atDay(1).atStartOfDay(), now);
        DateRange yearRange = new DateRange(LocalDate.of(now.getYear(), 1, 1).atStartOfDay(), now);

        List<AdDashboardOverviewResponse.LowStockItemDTO> lowStockProducts = getLowStockProducts();
        long activeVouchers = phieuGiamGiaRepository.countByStatusAndNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqual(EntityStatus.ACTIVE, now, now);
        long activePromotions = dotGiamGiaRepository.countByStatusAndNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqual(EntityStatus.ACTIVE, now, now);

        return AdDashboardOverviewResponse.builder()
                .today(buildStatisticCard(todayRange))
                .week(buildStatisticCard(weekRange))
                .month(buildStatisticCard(monthRange))
                .year(buildStatisticCard(yearRange))
                .totalCustomers(khachHangRepository.countByStatus(EntityStatus.ACTIVE))
                .activeStaff(nhanVienRepository.countByStatus(EntityStatus.ACTIVE))
                .activeVouchers(activeVouchers)
                .activePromotions(activePromotions)
                .topSellingProducts(getTopSellingProducts(monthRange))
                .lowStockProducts(lowStockProducts)
                .topCustomers(getTopCustomers(yearRange))
                .warnings(buildWarnings(lowStockProducts, activeVouchers, activePromotions))
                .build();
    }

    @Override
    public AdRevenueChartResponse getRevenueChart(String type) {
        LocalDateTime now = LocalDateTime.now();
        ChartRange chartRange = resolveChartRange(type, now);
        List<HoaDon> invoices = hoaDonRepository.findAllByStatusAndNgayThanhToanBetween(EntityStatus.ACTIVE, chartRange.start(), chartRange.end());

        Map<String, BigDecimal> buckets = new LinkedHashMap<>();
        chartRange.labels().forEach(label -> buckets.put(label, BigDecimal.ZERO));

        for (HoaDon invoice : invoices) {
            if (invoice.getNgayThanhToan() == null) {
                continue;
            }
            String bucket = chartRange.bucketFormatter().format(invoice.getNgayThanhToan());
            if (buckets.containsKey(bucket)) {
                buckets.put(bucket, buckets.get(bucket).add(getInvoiceAmount(invoice)));
            }
        }

        return AdRevenueChartResponse.builder()
                .type(chartRange.type())
                .labels(new ArrayList<>(buckets.keySet()))
                .currentData(new ArrayList<>(buckets.values()))
                .totalRevenue(invoices.stream().map(this::getInvoiceAmount).reduce(BigDecimal.ZERO, BigDecimal::add))
                .totalOrders((long) invoices.size())
                .build();
    }

    @Override
    public List<AdChartResponse> getOrderChart(String type) {
        LocalDateTime now = LocalDateTime.now();
        ChartRange chartRange = resolveChartRange(type, now);
        List<HoaDon> invoices = hoaDonRepository.findAllByStatusAndNgayThanhToanBetween(EntityStatus.ACTIVE, chartRange.start(), chartRange.end());

        Map<String, Long> buckets = new LinkedHashMap<>();
        chartRange.labels().forEach(label -> buckets.put(label, 0L));

        for (HoaDon invoice : invoices) {
            if (invoice.getNgayThanhToan() == null) {
                continue;
            }
            String bucket = chartRange.bucketFormatter().format(invoice.getNgayThanhToan());
            if (buckets.containsKey(bucket)) {
                buckets.put(bucket, buckets.get(bucket) + 1L);
            }
        }

        return buckets.entrySet().stream()
                .map(entry -> AdChartResponse.builder()
                        .name(entry.getKey())
                        .value(entry.getValue())
                        .build())
                .toList();
    }

    private AdDashboardOverviewResponse.StatisticCard buildStatisticCard(DateRange range) {
        List<HoaDon> invoices = hoaDonRepository.findAllByStatusAndNgayThanhToanBetween(EntityStatus.ACTIVE, range.start(), range.end());

        long onlineOrders = invoices.stream()
                .filter(invoice -> "ONLINE".equals(normalizeOrderType(invoice.getLoaiDon())))
                .count();

        long counterOrders = invoices.stream()
                .filter(invoice -> "COUNTER".equals(normalizeOrderType(invoice.getLoaiDon())))
                .count();

        BigDecimal revenue = invoices.stream()
                .map(this::getInvoiceAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return AdDashboardOverviewResponse.StatisticCard.builder()
                .revenue(revenue)
                .totalOrders((long) invoices.size())
                .onlineOrders(onlineOrders)
                .counterOrders(counterOrders)
                .build();
    }

    private List<AdDashboardOverviewResponse.TopItemDTO> getTopSellingProducts(DateRange range) {
        List<HoaDonChiTiet> details = hoaDonChiTietRepository.findDashboardDetails(EntityStatus.ACTIVE, range.start(), range.end());
        Map<String, ProductAggregate> aggregates = new LinkedHashMap<>();

        for (HoaDonChiTiet detail : details) {
            SanPhamChiTiet productDetail = detail.getSanPhamChiTiet();
            if (productDetail == null || productDetail.getSanPham() == null) {
                continue;
            }

            SanPham product = productDetail.getSanPham();
            String productId = product.getId();
            ProductAggregate aggregate = aggregates.computeIfAbsent(productId, key -> new ProductAggregate(
                    product.getId(),
                    product.getMa(),
                    product.getTenSanPham(),
                    getImage(productDetail),
                    0L,
                    BigDecimal.ZERO
            ));

            long quantity = detail.getSoLuong() == null ? 0L : detail.getSoLuong().longValue();
            aggregate.quantitySold += quantity;
            aggregate.revenue = aggregate.revenue.add(defaultIfNull(detail.getTongTien(), defaultIfNull(detail.getGia(), BigDecimal.ZERO).multiply(BigDecimal.valueOf(quantity))));
        }

        return aggregates.values().stream()
                .sorted(Comparator.comparing(ProductAggregate::quantitySold).reversed()
                        .thenComparing(ProductAggregate::revenue).reversed())
                .limit(5)
                .map(item -> AdDashboardOverviewResponse.TopItemDTO.builder()
                        .productId(item.productId)
                        .productCode(item.productCode)
                        .productName(item.productName)
                        .quantitySold(item.quantitySold)
                        .revenue(item.revenue)
                        .image(item.image)
                        .build())
                .toList();
    }

    private List<AdDashboardOverviewResponse.LowStockItemDTO> getLowStockProducts() {
        return sanPhamChiTietRepository.findDashboardProducts(EntityStatus.ACTIVE).stream()
                .filter(item -> item.getSoLuong() != null && item.getSoLuong() <= LOW_STOCK_THRESHOLD)
                .sorted(Comparator.comparing(SanPhamChiTiet::getSoLuong))
                .limit(10)
                .map(item -> AdDashboardOverviewResponse.LowStockItemDTO.builder()
                        .productDetailId(item.getId())
                        .productCode(item.getMa())
                        .productName(item.getSanPham() == null ? null : item.getSanPham().getTenSanPham())
                        .quantity(item.getSoLuong())
                        .price(item.getGiaBan())
                        .image(getImage(item))
                        .build())
                .toList();
    }

    private List<AdDashboardOverviewResponse.TopCustomerDTO> getTopCustomers(DateRange range) {
        List<HoaDon> invoices = hoaDonRepository.findDashboardInvoices(EntityStatus.ACTIVE, range.start(), range.end());
        Map<String, CustomerAggregate> aggregates = new LinkedHashMap<>();

        for (HoaDon invoice : invoices) {
            KhachHang customer = invoice.getKhachHang();
            if (customer == null) {
                continue;
            }

            CustomerAggregate aggregate = aggregates.computeIfAbsent(customer.getId(), key -> new CustomerAggregate(
                    customer.getId(),
                    customer.getMaKhachHang(),
                    customer.getTenKhachHang(),
                    0L,
                    BigDecimal.ZERO
            ));

            aggregate.totalOrders += 1;
            aggregate.totalSpent = aggregate.totalSpent.add(getInvoiceAmount(invoice));
        }

        return aggregates.values().stream()
                .sorted(Comparator.comparing(CustomerAggregate::totalSpent).reversed()
                        .thenComparing(CustomerAggregate::totalOrders).reversed())
                .limit(5)
                .map(item -> AdDashboardOverviewResponse.TopCustomerDTO.builder()
                        .customerId(item.customerId)
                        .customerCode(item.customerCode)
                        .customerName(item.customerName)
                        .totalOrders(item.totalOrders)
                        .totalSpent(item.totalSpent)
                        .build())
                .toList();
    }

    private List<String> buildWarnings(List<AdDashboardOverviewResponse.LowStockItemDTO> lowStockProducts, long activeVouchers, long activePromotions) {
        List<String> warnings = new ArrayList<>();
        if (!lowStockProducts.isEmpty()) {
            warnings.add("Co " + lowStockProducts.size() + " san pham chi tiet dang o nguong ton kho thap");
        }
        if (activeVouchers == 0) {
            warnings.add("Khong co voucher nao dang hoat dong");
        }
        if (activePromotions == 0) {
            warnings.add("Khong co dot giam gia nao dang hoat dong");
        }
        return warnings;
    }

    private BigDecimal getInvoiceAmount(HoaDon invoice) {
        return defaultIfNull(invoice.getTongTienSauGiam(), defaultIfNull(invoice.getTongTien(), BigDecimal.ZERO));
    }

    private BigDecimal defaultIfNull(BigDecimal source, BigDecimal fallback) {
        return source == null ? fallback : source;
    }

    private String getImage(SanPhamChiTiet productDetail) {
        if (productDetail.getAnhSanPham() == null) {
            return null;
        }
        return productDetail.getAnhSanPham().getDuongDanAnh();
    }

    private String normalizeOrderType(String orderType) {
        if (orderType == null) {
            return "OTHER";
        }
        String normalized = orderType.trim().toUpperCase(Locale.ROOT);
        if ("ONLINE".equals(normalized)) {
            return "ONLINE";
        }
        if (List.of("OFFLINE", "TAI_QUAY", "COUNTER", "POS").contains(normalized)) {
            return "COUNTER";
        }
        return "OTHER";
    }

    private ChartRange resolveChartRange(String type, LocalDateTime now) {
        String normalizedType = type == null ? "week" : type.trim().toLowerCase(Locale.ROOT);
        return switch (normalizedType) {
            case "today" -> buildTodayRange(now);
            case "month" -> buildMonthRange(now);
            case "year" -> buildYearRange(now);
            default -> buildWeekRange(now);
        };
    }

    private ChartRange buildTodayRange(LocalDateTime now) {
        LocalDateTime start = now.toLocalDate().atStartOfDay();
        List<String> labels = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            labels.add(String.format("%02d:00", hour));
        }
        return new ChartRange("today", start, now, DateTimeFormatter.ofPattern("HH:00"), labels);
    }

    private ChartRange buildWeekRange(LocalDateTime now) {
        LocalDate startDate = now.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            labels.add(startDate.plusDays(i).format(DateTimeFormatter.ofPattern("dd/MM")));
        }
        return new ChartRange("week", startDate.atStartOfDay(), now, DateTimeFormatter.ofPattern("dd/MM"), labels);
    }

    private ChartRange buildMonthRange(LocalDateTime now) {
        YearMonth yearMonth = YearMonth.from(now);
        LocalDate startDate = yearMonth.atDay(1);
        int daysInMonth = yearMonth.lengthOfMonth();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < daysInMonth; i++) {
            labels.add(startDate.plusDays(i).format(DateTimeFormatter.ofPattern("dd/MM")));
        }
        return new ChartRange("month", startDate.atStartOfDay(), now, DateTimeFormatter.ofPattern("dd/MM"), labels);
    }

    private ChartRange buildYearRange(LocalDateTime now) {
        LocalDate startDate = LocalDate.of(now.getYear(), 1, 1);
        List<String> labels = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            labels.add(YearMonth.of(now.getYear(), month).format(DateTimeFormatter.ofPattern("MM/yyyy")));
        }
        return new ChartRange("year", startDate.atStartOfDay(), now.with(LocalTime.MAX), DateTimeFormatter.ofPattern("MM/yyyy"), labels);
    }

    private record DateRange(LocalDateTime start, LocalDateTime end) {
    }

    private record ChartRange(
            String type,
            LocalDateTime start,
            LocalDateTime end,
            DateTimeFormatter bucketFormatter,
            List<String> labels
    ) {
    }

    private static final class ProductAggregate {
        private final String productId;
        private final String productCode;
        private final String productName;
        private final String image;
        private long quantitySold;
        private BigDecimal revenue;

        private ProductAggregate(String productId, String productCode, String productName, String image, long quantitySold, BigDecimal revenue) {
            this.productId = productId;
            this.productCode = productCode;
            this.productName = productName;
            this.image = image;
            this.quantitySold = quantitySold;
            this.revenue = revenue;
        }

        private long quantitySold() {
            return quantitySold;
        }

        private BigDecimal revenue() {
            return revenue;
        }
    }

    private static final class CustomerAggregate {
        private final String customerId;
        private final String customerCode;
        private final String customerName;
        private long totalOrders;
        private BigDecimal totalSpent;

        private CustomerAggregate(String customerId, String customerCode, String customerName, long totalOrders, BigDecimal totalSpent) {
            this.customerId = customerId;
            this.customerCode = customerCode;
            this.customerName = customerName;
            this.totalOrders = totalOrders;
            this.totalSpent = totalSpent;
        }

        private BigDecimal totalSpent() {
            return totalSpent;
        }

        private long totalOrders() {
            return totalOrders;
        }
    }
}
