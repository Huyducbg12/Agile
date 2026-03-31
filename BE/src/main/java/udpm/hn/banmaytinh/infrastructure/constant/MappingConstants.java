package udpm.hn.banmaytinh.infrastructure.constant;

public class MappingConstants {

    public static final String MANAGE = "/manage";

    public static final String STAFF = "/staff";

    public static final String CUSTOMER = "/customer";

    public static final String API_VERSION_PREFIX = "/api/v1";

    public static final String ADMIN = "/admin";

    public static final String API_ADMIN_PREFIX = API_VERSION_PREFIX + ADMIN;

    public static final String API_STAFF_PREFIX = API_VERSION_PREFIX + STAFF;

    public static final String API_CUSTOMER_PREFIX = API_VERSION_PREFIX + CUSTOMER;

    public static final String API_AUTH_PREFIX = API_VERSION_PREFIX + "/auth";

    public static final String API_AUTH_REGISTER = API_AUTH_PREFIX + "/register";

    public static final String API_LOGIN = API_VERSION_PREFIX + "/login";

    public static final String API_AUTH_REFRESH = API_AUTH_PREFIX + "/refresh";

    public static final String API_AUTH_ME = API_AUTH_PREFIX + "/me";

    public static final String API_AUTH_LOGOUT = API_AUTH_PREFIX + "/logout";

    public static final String API_AUTH_CHANGE_PASSWORD = API_AUTH_PREFIX + "/change-password";

    public static final String API_ADMIN_PREFIX_PRODUCTS = API_ADMIN_PREFIX + "/products";

    public static final String API_ADMIN_PREFIX_DISCOUNT = API_ADMIN_PREFIX + "/discounts";

    public static final String API_ADMIN_PREFIX_CUSTOMERS = API_ADMIN_PREFIX + "/customers";

    public static final String API_ADMIN_BAN_HANG = API_ADMIN_PREFIX + "/ban-hang";

    public static final String API_ADMIN_HOA_DON = API_ADMIN_PREFIX + "/hoa-don";

    public static final String API_ADMIN_PREFIX_PRODUCTS_BRAND = API_ADMIN_PREFIX_PRODUCTS + "/brand";

    public static final String API_ADMIN_PREFIX_PRODUCTS_PRODUCT = API_ADMIN_PREFIX_PRODUCTS;

    public static final String API_ADMIN_PREFIX_PRODUCTS_DETAIL = API_ADMIN_PREFIX_PRODUCTS + "/product-detail";

    public static final String API_ADMIN_PREFIX_DISCOUNT_VOUCHER = API_ADMIN_PREFIX_DISCOUNT + "/voucher";

    public static final String API_ADMIN_PREFIX_DISCOUNT_DISCOUNT = API_ADMIN_PREFIX_DISCOUNT + "/discount";

    public static final String API_ADMIN_PREFIX_DISCOUNT_DETAIL = API_ADMIN_PREFIX_DISCOUNT + "/detail";

    public static final String API_ADMIN_PREFIX_STAFF = API_ADMIN_PREFIX + "/staff";

    public static final String API_ADMIN_PREFIX_STATISTICS = API_ADMIN_PREFIX + "/statistics";

    public static final String API_ADMIN_PREFIX_INVENTORY = API_ADMIN_PREFIX + "/inventory";

    public static final String API_ADMIN_MEDIA = API_ADMIN_PREFIX + "/media";

    public static final String API_ADMIN_THUONG_HIEU = API_ADMIN_PREFIX + "/thuong-hieu";

    public static final String API_ADMIN_SAN_PHAM = API_ADMIN_PREFIX + "/san-pham";

    public static final String API_ADMIN_SAN_PHAM_CHI_TIET = API_ADMIN_PREFIX + "/san-pham-chi-tiet";

    public static final String API_ADMIN_KHACH_HANG = API_ADMIN_PREFIX + "/khach-hang";

    public static final String API_ADMIN_NHAN_VIEN = API_ADMIN_PREFIX + "/nhan-vien";

    public static final String API_ADMIN_PHIEU_GIAM_GIA = API_ADMIN_PREFIX + "/phieu-giam-gia";

    public static final String API_ADMIN_MAN_HINH = API_ADMIN_PREFIX + "/man-hinh";

    public static final String API_ADMIN_CONG_KET_NOI = API_ADMIN_PREFIX + "/cong-ket-noi";

    public static final String API_ADMIN_HE_DIEU_HANH = API_ADMIN_PREFIX + "/he-dieu-hanh";

    public static final String API_ADMIN_PIN = API_ADMIN_PREFIX + "/pin";

    public static final String API_ADMIN_CPU = API_ADMIN_PREFIX + "/cpu";

    public static final String API_ADMIN_GPU = API_ADMIN_PREFIX + "/gpu";

    public static final String API_ADMIN_RAM = API_ADMIN_PREFIX + "/ram";

    public static final String API_ADMIN_O_CUNG = API_ADMIN_PREFIX + "/o-cung";

    public static final String API_ADMIN_CHAT_LIEU = API_ADMIN_PREFIX + "/chat-lieu";

    public static final String API_ADMIN_MAU_SAC = API_ADMIN_PREFIX + "/mau-sac";

    public static final String API_ADMIN_ANH_SAN_PHAM = API_ADMIN_PREFIX + "/anh-san-pham";

    public static final String API_ADMIN_IMEI = API_ADMIN_PREFIX + "/imei";

    public static final String API_ADMIN_HINH_THUC_VAN_CHUYEN = API_ADMIN_PREFIX + "/hinh-thuc-van-chuyen";

    public static final String API_ADMIN_DIA_CHI = API_ADMIN_PREFIX + "/dia-chi";

    public static final String API_ADMIN_PHAN_QUYEN = API_ADMIN_PREFIX + "/phan-quyen";

    public static final String API_ADMIN_TAI_KHOAN = API_ADMIN_PREFIX + "/tai-khoan";

    public static final String API_ADMIN_IMEI_DA_BAN = API_ADMIN_PREFIX + "/imei-da-ban";

    public static final String API_ADMIN_AUDIT_LOG = API_ADMIN_PREFIX + "/audit-logs";

    private MappingConstants() {
    }
}
