const env = import.meta.env || {}

function resolveRuntimeOrigin(rawUrl: string | undefined, fallbackPort: string) {
  if (!rawUrl) {
    if (typeof window === 'undefined') {
      return `http://localhost:${fallbackPort}`
    }

    return `${window.location.protocol}//${window.location.hostname}:${fallbackPort}`
  }

  try {
    const parsedUrl = new URL(rawUrl)
    if (typeof window !== 'undefined') {
      const browserHost = window.location.hostname
      const isLocalHost = ['localhost', '127.0.0.1'].includes(parsedUrl.hostname)
      const isRemoteBrowser = !['localhost', '127.0.0.1'].includes(browserHost)

      if (isLocalHost && isRemoteBrowser) {
        parsedUrl.hostname = browserHost
      }
    }

    return parsedUrl.toString().replace(/\/$/, '')
  }
  catch {
    return rawUrl.replace(/\/$/, '')
  }
}

export const VITE_BASE_URL_SERVER = resolveRuntimeOrigin(env.VITE_BASE_URL_SERVER as string, '8080')
export const VITE_BASE_URL_CLIENT = resolveRuntimeOrigin(env.VITE_BASE_URL_CLIENT as string, '5174')

export const API_URL = `${VITE_BASE_URL_SERVER}/api/v1` as string

export const PREFIX_API_AUTH = `${API_URL}/auth` as string
export const API_AUTH_LOGIN = `${API_URL}/login` as string
export const API_AUTH_ME = `${PREFIX_API_AUTH}/me` as string
export const API_AUTH_REFRESH = `${PREFIX_API_AUTH}/refresh` as string
export const API_AUTH_LOGOUT = `${PREFIX_API_AUTH}/logout` as string
export const API_AUTH_CHANGE_PASSWORD = `${PREFIX_API_AUTH}/change-password` as string

export const PREFIX_API_ADMIN = `${API_URL}/admin` as string

export const API_ADMIN_STATISTICS = `${PREFIX_API_ADMIN}/statistics` as string
export const API_ADMIN_STAFF = `${PREFIX_API_ADMIN}/staff` as string
export const API_ADMIN_CUSTOMERS = `${PREFIX_API_ADMIN}/customers` as string
export const API_ADMIN_DISCOUNTS = `${PREFIX_API_ADMIN}/discounts` as string
export const API_ADMIN_DISCOUNTS_VOUCHER = `${API_ADMIN_DISCOUNTS}/voucher` as string
export const API_ADMIN_DISCOUNT = `${API_ADMIN_DISCOUNTS}/discount` as string
export const API_ADMIN_DISCOUNT_DETAIL = `${API_ADMIN_DISCOUNTS}/detail` as string
export const API_ADMIN_INVENTORY = `${PREFIX_API_ADMIN}/inventory` as string
export const API_ADMIN_MEDIA = `${PREFIX_API_ADMIN}/media` as string
export const API_ADMIN_AUDIT_LOG = `${PREFIX_API_ADMIN}/audit-logs` as string
export const PREFIX_API_BAN_HANG_ADMIN = `${PREFIX_API_ADMIN}/ban-hang` as string
export const PREFIX_API_HOA_DON_ADMIN = `${PREFIX_API_ADMIN}/hoa-don` as string

export const API_ADMIN_SAN_PHAM = `${PREFIX_API_ADMIN}/san-pham` as string
export const API_ADMIN_SAN_PHAM_CHI_TIET = `${PREFIX_API_ADMIN}/san-pham-chi-tiet` as string
export const API_ADMIN_THUONG_HIEU = `${PREFIX_API_ADMIN}/thuong-hieu` as string
export const API_ADMIN_MAN_HINH = `${PREFIX_API_ADMIN}/man-hinh` as string
export const API_ADMIN_HE_DIEU_HANH = `${PREFIX_API_ADMIN}/he-dieu-hanh` as string
export const API_ADMIN_PIN = `${PREFIX_API_ADMIN}/pin` as string
export const API_ADMIN_CONG_KET_NOI = `${PREFIX_API_ADMIN}/cong-ket-noi` as string
export const API_ADMIN_CPU = `${PREFIX_API_ADMIN}/cpu` as string
export const API_ADMIN_GPU = `${PREFIX_API_ADMIN}/gpu` as string
export const API_ADMIN_RAM = `${PREFIX_API_ADMIN}/ram` as string
export const API_ADMIN_O_CUNG = `${PREFIX_API_ADMIN}/o-cung` as string
export const API_ADMIN_CHAT_LIEU = `${PREFIX_API_ADMIN}/chat-lieu` as string
export const API_ADMIN_MAU_SAC = `${PREFIX_API_ADMIN}/mau-sac` as string
export const API_ADMIN_IMEI = `${PREFIX_API_ADMIN}/imei` as string
export const API_ADMIN_ANH_SAN_PHAM = `${PREFIX_API_ADMIN}/anh-san-pham` as string

export const API_ADMIN_PRODUCTS = API_ADMIN_SAN_PHAM
export const API_ADMIN_PRODUCT_DETAIL = API_ADMIN_SAN_PHAM_CHI_TIET
export const API_ADMIN_PRODUCT_BRAND = API_ADMIN_THUONG_HIEU
export const API_ADMIN_PRODUCT_SCREEN = API_ADMIN_MAN_HINH
export const API_ADMIN_PRODUCT_OPERATING_SYSTEM = API_ADMIN_HE_DIEU_HANH
export const API_ADMIN_BATTERY = API_ADMIN_PIN
export const API_ADMIN_PRODUCT_CPU = API_ADMIN_CPU
export const API_ADMIN_PRODUCT_GPU = API_ADMIN_GPU
export const API_ADMIN_COLOR = API_ADMIN_MAU_SAC
export const API_ADMIN_HARD_DRIVE = API_ADMIN_O_CUNG
export const API_ADMIN_MATERIAL = API_ADMIN_CHAT_LIEU

// Client compatibility constants kept from the reference project structure.
// These modules are currently outside the admin scope but still participate in build-time imports.
export const PREFIX_API_CUSTOMER = `${API_URL}/customer` as string
export const API_CUSTOMER_CARTS = `${PREFIX_API_CUSTOMER}/carts` as string
export const API_CUSTOMER_CUSTOMERS = `${PREFIX_API_CUSTOMER}/customers` as string
export const API_CUSTOMER_PRODUCT_DETAIL = API_ADMIN_PRODUCT_DETAIL
export const API_CUSTOMER_CUSTOMER_ADDRESSES = (customerId: string) =>
  `${API_CUSTOMER_CUSTOMERS}/${customerId}/addresses`

export const API_ORDER_ONLINE = PREFIX_API_BAN_HANG_ADMIN
export const API_INVOICES_ORDER_ONLINE = PREFIX_API_HOA_DON_ADMIN

export const API_ADMIN_GEO = `${PREFIX_API_ADMIN}/geo` as string
export const API_ADMIN_SALES = PREFIX_API_BAN_HANG_ADMIN

export const API_PREFIX_ORDER_ONLINE_PRODUCT = API_ADMIN_PRODUCTS
export const API_PREFIX_ORDER_ONLINE_PRODUCT_DETAIL = API_ADMIN_PRODUCT_DETAIL
export const API_PREFIX_ORDER_ONLINE_DISCOUNT = API_ADMIN_DISCOUNT
export const API_PREFIX_ORDER_ONLINE_DISCOUNTS = API_ADMIN_DISCOUNTS
export const API_PREFIX_ORDER_ONLINE_VOUCHER = API_ADMIN_DISCOUNTS_VOUCHER
