<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import {
  NAlert,
  NAvatar,
  NButton,
  NCard,
  NEmpty,
  NIcon,
  NInput,
  NModal,
  NPagination,
  NScrollbar,
  NSelect,
  NSpace,
  NSpin,
  NTag,
  NThing,
  useDialog,
  useMessage,
} from 'naive-ui'
import {
  AddCircleOutline,
  ArrowForwardOutline,
  BagHandleOutline,
  CheckmarkCircleOutline,
  CloseCircleOutline,
  PersonAddOutline,
  RefreshOutline,
  RemoveOutline,
  SearchOutline,
  TicketOutline,
  TrashOutline,
} from '@vicons/ionicons5'
import { VITE_BASE_URL_SERVER } from '@/constants/url'
import defaultAvatar from '@/assets/svg/default-avatar.svg'
import {
  addPosInvoiceItem,
  applyPosVoucher,
  assignPosCustomer,
  cancelPosInvoice,
  checkoutPosInvoice,
  clearPosCustomer,
  clearPosVoucher,
  createPosInvoice,
  getPosApplicableVouchers,
  getPosDraftInvoices,
  getPosInvoiceDetail,
  getPosProducts,
  removePosInvoiceItem,
  type PosCartItem,
  type PosInvoiceDetail,
  type PosInvoiceSummary,
  type PosProduct,
  type PosVoucher,
  updatePosInvoiceItem,
} from '@/service/api/admin/pos.api'
import { getCustomers, type Customer } from '@/service/api/admin/users/customer/customer'

const message = useMessage()
const dialog = useDialog()

const invoiceLoading = ref(false)
const invoiceActionLoading = ref(false)
const productLoading = ref(false)
const customerLoading = ref(false)
const customerModalVisible = ref(false)
const selectedInvoiceId = ref<string | null>(null)
const invoiceDetail = ref<PosInvoiceDetail | null>(null)
const draftInvoices = ref<PosInvoiceSummary[]>([])
const productPage = ref<{ data: PosProduct[], totalElements: number }>({ data: [], totalElements: 0 })
const voucherOptions = ref<PosVoucher[]>([])
const customerRows = ref<Customer[]>([])
const customerTotal = ref(0)
const cartActionId = ref<string | null>(null)
const productActionId = ref<string | null>(null)
const invoiceError = ref('')
const productError = ref('')
const customerError = ref('')

let destroyed = false
let invoiceRequestToken = 0
let productRequestToken = 0
let customerRequestToken = 0

const productFilter = reactive({
  keyword: '',
  page: 1,
  size: 8,
  onlyAvailable: true,
})

const customerFilter = reactive({
  keyword: '',
  page: 1,
  size: 6,
})

const checkoutForm = reactive({
  ghiChu: '',
})

const selectedInvoiceItems = computed(() => invoiceDetail.value?.items || [])
const selectedCustomerName = computed(() => invoiceDetail.value?.tenKhachHang || 'Khách vãng lai')
const subtotal = computed(() => Number(invoiceDetail.value?.tongTienHang || 0))
const discountAmount = computed(() => Number(invoiceDetail.value?.giaTriGiamVoucher || 0))
const shippingFee = computed(() => Number(invoiceDetail.value?.phiVanChuyen || 0))
const totalAmount = computed(() => Number(invoiceDetail.value?.tongTienThanhToan || 0))

const selectedVoucherId = computed({
  get: () => invoiceDetail.value?.phieuGiamGiaId || null,
  set: async (value: string | null) => {
    if (!selectedInvoiceId.value) {
      return
    }

    try {
      invoiceActionLoading.value = true
      if (!value) {
        const response = await clearPosVoucher(selectedInvoiceId.value)
        if (!response.isSuccess) {
          throw new Error(response.message)
        }
      }
      else {
        const response = await applyPosVoucher(selectedInvoiceId.value, { phieuGiamGiaId: value })
        if (!response.isSuccess) {
          throw new Error(response.message)
        }
      }
      await refreshInvoiceContext(selectedInvoiceId.value)
    }
    catch (error) {
      message.error(getErrorMessage(error, 'Không thể cập nhật voucher'))
    }
    finally {
      invoiceActionLoading.value = false
    }
  },
})

function formatCurrency(value: number) {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0,
  }).format(Number(value || 0))
}

function formatDate(timestamp?: number | null) {
  if (!timestamp) {
    return '---'
  }
  return new Date(timestamp).toLocaleString('vi-VN')
}

function getErrorMessage(error: unknown, fallback: string) {
  if (typeof error === 'object' && error && 'response' in error) {
    const responseMessage = (error as any).response?.data?.message
    if (typeof responseMessage === 'string' && responseMessage.trim()) {
      return responseMessage
    }
  }
  if (typeof error === 'object' && error && 'message' in error && typeof (error as any).message === 'string') {
    return (error as any).message || fallback
  }
  return fallback
}

function buildProductSpec(product: PosProduct | PosCartItem) {
  return [
    product.tenThuongHieu,
    product.tenCpu,
    product.tenRam,
    'tenOCung' in product ? product.tenOCung : null,
    'tenMauSac' in product ? product.tenMauSac : null,
  ].filter(Boolean).join(' · ') || 'Chưa cập nhật cấu hình'
}

function resolveImageUrl(path?: string | null) {
  if (!path) {
    return defaultAvatar
  }
  if (/^https?:\/\//i.test(path)) {
    return path
  }
  if (path.startsWith('/')) {
    return `${VITE_BASE_URL_SERVER}${path}`
  }
  return `${VITE_BASE_URL_SERVER}/${path}`
}

function getInvoiceTagType(status?: string | null) {
  switch ((status || '').toUpperCase()) {
    case 'PAID':
      return 'success'
    case 'CANCELLED':
      return 'error'
    default:
      return 'warning'
  }
}

function getInvoiceStatusLabel(status?: string | null) {
  switch ((status || '').toUpperCase()) {
    case 'PAID':
      return 'Hoàn thành'
    case 'CANCELLED':
      return 'Đã hủy'
    default:
      return 'Hóa đơn chờ'
  }
}

function isStaleRequest(token: number, currentToken: number) {
  return destroyed || token !== currentToken
}

async function loadDraftInvoices(token: number) {
  try {
    const response = await getPosDraftInvoices()
    if (!response.isSuccess) {
      throw new Error(response.message)
    }
    if (isStaleRequest(token, invoiceRequestToken)) {
      return []
    }
    const invoices = response.data || []
    draftInvoices.value = invoices
    return invoices
  }
  catch (error) {
    if (!isStaleRequest(token, invoiceRequestToken)) {
      draftInvoices.value = []
      invoiceError.value = getErrorMessage(error, 'Không thể tải danh sách hóa đơn chờ')
    }
    return []
  }
}

async function loadInvoiceDetail(invoiceId: string, token: number) {
  const [detailResult, voucherResult] = await Promise.allSettled([
    getPosInvoiceDetail(invoiceId),
    getPosApplicableVouchers(invoiceId),
  ])

  if (isStaleRequest(token, invoiceRequestToken)) {
    return
  }

  if (detailResult.status !== 'fulfilled' || !detailResult.value.isSuccess) {
    throw new Error(
      detailResult.status === 'fulfilled'
        ? detailResult.value.message
        : 'Không thể tải chi tiết hóa đơn',
    )
  }

  invoiceDetail.value = detailResult.value.data
  checkoutForm.ghiChu = detailResult.value.data?.ghiChu || ''

  if (voucherResult.status === 'fulfilled' && voucherResult.value.isSuccess) {
    voucherOptions.value = voucherResult.value.data || []
  }
  else {
    voucherOptions.value = []
  }
}

async function refreshInvoiceContext(preferredId?: string | null) {
  const token = ++invoiceRequestToken
  invoiceLoading.value = true
  invoiceError.value = ''

  try {
    const invoices = await loadDraftInvoices(token)
    if (isStaleRequest(token, invoiceRequestToken)) {
      return
    }

    const nextInvoiceId = preferredId && invoices.some(invoice => invoice.id === preferredId)
      ? preferredId
      : invoices[0]?.id || null

    selectedInvoiceId.value = nextInvoiceId

    if (!nextInvoiceId) {
      invoiceDetail.value = null
      voucherOptions.value = []
      checkoutForm.ghiChu = ''
      return
    }

    await loadInvoiceDetail(nextInvoiceId, token)
  }
  catch (error) {
    if (!isStaleRequest(token, invoiceRequestToken)) {
      invoiceDetail.value = null
      voucherOptions.value = []
      checkoutForm.ghiChu = ''
      invoiceError.value = getErrorMessage(error, 'Không thể đồng bộ hóa đơn chờ')
    }
  }
  finally {
    if (!isStaleRequest(token, invoiceRequestToken)) {
      invoiceLoading.value = false
    }
  }
}

async function loadProducts() {
  const token = ++productRequestToken
  productLoading.value = true
  productError.value = ''
  try {
    const response = await getPosProducts({
      keyword: productFilter.keyword.trim() || undefined,
      page: productFilter.page,
      size: productFilter.size,
      onlyAvailable: productFilter.onlyAvailable,
    })

    if (!response.isSuccess) {
      throw new Error(response.message)
    }

    if (isStaleRequest(token, productRequestToken)) {
      return
    }

    productPage.value = {
      data: response.data?.data || [],
      totalElements: response.data?.totalElements || 0,
    }
  }
  catch (error) {
    if (!isStaleRequest(token, productRequestToken)) {
      productPage.value = { data: [], totalElements: 0 }
      productError.value = getErrorMessage(error, 'Không thể tải sản phẩm bán tại quầy')
      message.error(productError.value)
    }
  }
  finally {
    if (!isStaleRequest(token, productRequestToken)) {
      productLoading.value = false
    }
  }
}

async function loadCustomers() {
  const token = ++customerRequestToken
  customerLoading.value = true
  customerError.value = ''
  try {
    const response = await getCustomers({
      page: customerFilter.page,
      size: customerFilter.size,
      keyword: customerFilter.keyword.trim() || undefined,
      customerStatus: 1,
      sortBy: 'created_date',
      orderBy: 'desc',
    })

    if (isStaleRequest(token, customerRequestToken)) {
      return
    }

    customerRows.value = response.data.data?.data || []
    customerTotal.value = response.data.data?.totalElements || 0
  }
  catch (error) {
    if (!isStaleRequest(token, customerRequestToken)) {
      customerRows.value = []
      customerTotal.value = 0
      customerError.value = getErrorMessage(error, 'Không thể tải danh sách khách hàng')
      message.error(customerError.value)
    }
  }
  finally {
    if (!isStaleRequest(token, customerRequestToken)) {
      customerLoading.value = false
    }
  }
}

async function handleCreateInvoice() {
  if (draftInvoices.value.length >= 10) {
    message.warning('Chỉ được tạo tối đa 10 hóa đơn chờ')
    return
  }

  try {
    invoiceActionLoading.value = true
    const response = await createPosInvoice({ loaiDon: 'TAI_QUAY' })
    if (!response.isSuccess || !response.data?.id) {
      throw new Error(response.message)
    }
    message.success('Đã tạo hóa đơn nháp mới')
    await refreshInvoiceContext(response.data.id)
  }
  catch (error) {
    message.error(getErrorMessage(error, 'Không thể tạo hóa đơn nháp'))
  }
  finally {
    invoiceActionLoading.value = false
  }
}

async function ensureSelectedInvoice() {
  if (selectedInvoiceId.value) {
    return selectedInvoiceId.value
  }

  if (draftInvoices.value.length >= 10) {
    throw new Error('Chỉ được tạo tối đa 10 hóa đơn chờ')
  }

  const response = await createPosInvoice({ loaiDon: 'TAI_QUAY' })
  if (!response.isSuccess || !response.data?.id) {
    throw new Error(response.message || 'Không thể tạo hóa đơn nháp')
  }

  await refreshInvoiceContext(response.data.id)
  return response.data.id
}

async function handleAddProduct(product: PosProduct) {
  try {
    productActionId.value = product.id
    const invoiceId = await ensureSelectedInvoice()
    const response = await addPosInvoiceItem(invoiceId, {
      sanPhamChiTietId: product.id,
      soLuong: 1,
    })

    if (!response.isSuccess) {
      throw new Error(response.message)
    }

    message.success(`Đã thêm ${product.tenSanPham} vào hóa đơn`)
    await refreshInvoiceContext(invoiceId)
    await loadProducts()
  }
  catch (error) {
    message.error(getErrorMessage(error, 'Không thể thêm sản phẩm vào hóa đơn'))
  }
  finally {
    productActionId.value = null
  }
}

async function handleUpdateItemQuantity(item: PosCartItem, nextQuantity: number) {
  if (!selectedInvoiceId.value) {
    return
  }

  if (nextQuantity < 1) {
    await handleRemoveItem(item)
    return
  }

  if (item.soLuongTon != null && nextQuantity > item.soLuongTon) {
    message.warning('Số lượng vượt quá tồn kho hiện tại')
    return
  }

  try {
    cartActionId.value = item.id
    const response = await updatePosInvoiceItem(item.id, { soLuong: nextQuantity })
    if (!response.isSuccess) {
      throw new Error(response.message)
    }
    await refreshInvoiceContext(selectedInvoiceId.value)
    await loadProducts()
  }
  catch (error) {
    message.error(getErrorMessage(error, 'Không thể cập nhật số lượng sản phẩm'))
  }
  finally {
    cartActionId.value = null
  }
}

async function handleRemoveItem(item: PosCartItem) {
  if (!selectedInvoiceId.value) {
    return
  }

  try {
    cartActionId.value = item.id
    const response = await removePosInvoiceItem(item.id)
    if (!response.isSuccess) {
      throw new Error(response.message)
    }
    await refreshInvoiceContext(selectedInvoiceId.value)
    await loadProducts()
  }
  catch (error) {
    message.error(getErrorMessage(error, 'Không thể xóa sản phẩm khỏi hóa đơn'))
  }
  finally {
    cartActionId.value = null
  }
}

async function handleAssignCustomer(customerId: string) {
  if (!selectedInvoiceId.value) {
    return
  }

  try {
    invoiceActionLoading.value = true
    const response = await assignPosCustomer(selectedInvoiceId.value, { khachHangId: customerId })
    if (!response.isSuccess) {
      throw new Error(response.message)
    }

    customerModalVisible.value = false
    message.success('Đã gán khách hàng cho hóa đơn')
    await refreshInvoiceContext(selectedInvoiceId.value)
  }
  catch (error) {
    message.error(getErrorMessage(error, 'Không thể gán khách hàng'))
  }
  finally {
    invoiceActionLoading.value = false
  }
}

async function handleClearCustomer() {
  if (!selectedInvoiceId.value) {
    return
  }

  dialog.warning({
    title: 'Bỏ chọn khách hàng',
    content: 'Hóa đơn sẽ trở về trạng thái khách vãng lai. Bạn có muốn tiếp tục không?',
    positiveText: 'Bỏ chọn',
    negativeText: 'Giữ lại',
    async onPositiveClick() {
      try {
        invoiceActionLoading.value = true
        const response = await clearPosCustomer(selectedInvoiceId.value as string)
        if (!response.isSuccess) {
          throw new Error(response.message)
        }
        message.success('Đã bỏ chọn khách hàng')
        await refreshInvoiceContext(selectedInvoiceId.value)
      }
      catch (error) {
        message.error(getErrorMessage(error, 'Không thể bỏ chọn khách hàng'))
      }
      finally {
        invoiceActionLoading.value = false
      }
    },
  })
}

function openCustomerModal() {
  customerModalVisible.value = true
  customerFilter.page = 1
  void loadCustomers()
}

function handleSearchProducts() {
  productFilter.page = 1
  void loadProducts()
}

function handleSearchCustomers() {
  customerFilter.page = 1
  void loadCustomers()
}

async function handleCheckoutInvoice() {
  if (!selectedInvoiceId.value || !invoiceDetail.value) {
    message.warning('Vui lòng chọn hóa đơn cần thanh toán')
    return
  }

  if (!selectedInvoiceItems.value.length) {
    message.warning('Hóa đơn chưa có sản phẩm')
    return
  }

  dialog.success({
    title: 'Xác nhận thanh toán',
    content: `Thanh toán hóa đơn ${invoiceDetail.value.maHoaDon} với tổng tiền ${formatCurrency(totalAmount.value)}?`,
    positiveText: 'Thanh toán',
    negativeText: 'Hủy',
    async onPositiveClick() {
      try {
        invoiceActionLoading.value = true
        const response = await checkoutPosInvoice(selectedInvoiceId.value as string, {
          loaiDon: 'TAI_QUAY',
          khachHangId: invoiceDetail.value?.khachHangId || undefined,
          phieuGiamGiaId: invoiceDetail.value?.phieuGiamGiaId || undefined,
          ghiChu: checkoutForm.ghiChu.trim() || undefined,
        })

        if (!response.isSuccess) {
          throw new Error(response.message)
        }

        message.success('Thanh toán hóa đơn thành công')
        await refreshInvoiceContext(null)
        await loadProducts()
      }
      catch (error) {
        message.error(getErrorMessage(error, 'Không thể thanh toán hóa đơn'))
      }
      finally {
        invoiceActionLoading.value = false
      }
    },
  })
}

async function handleCancelInvoice() {
  if (!selectedInvoiceId.value || !invoiceDetail.value) {
    return
  }

  dialog.warning({
    title: 'Hủy hóa đơn nháp',
    content: `Bạn có chắc muốn hủy hóa đơn ${invoiceDetail.value.maHoaDon}?`,
    positiveText: 'Hủy hóa đơn',
    negativeText: 'Quay lại',
    async onPositiveClick() {
      try {
        invoiceActionLoading.value = true
        const response = await cancelPosInvoice(selectedInvoiceId.value as string, {
          lyDo: checkoutForm.ghiChu.trim() || undefined,
        })

        if (!response.isSuccess) {
          throw new Error(response.message)
        }

        message.success('Đã hủy hóa đơn nháp')
        await refreshInvoiceContext(null)
      }
      catch (error) {
        message.error(getErrorMessage(error, 'Không thể hủy hóa đơn'))
      }
      finally {
        invoiceActionLoading.value = false
      }
    },
  })
}

watch(
  () => productFilter.onlyAvailable,
  () => {
    productFilter.page = 1
    void loadProducts()
  },
)

watch(
  () => productFilter.page,
  () => {
    void loadProducts()
  },
)

watch(
  () => customerFilter.page,
  () => {
    if (customerModalVisible.value) {
      void loadCustomers()
    }
  },
)

watch(customerModalVisible, (value) => {
  if (value) {
    void loadCustomers()
  }
})

onMounted(async () => {
  const results = await Promise.allSettled([
    refreshInvoiceContext(null),
    loadProducts(),
  ])

  const failedResult = results.find(result => result.status === 'rejected')
  if (!destroyed && failedResult?.status === 'rejected') {
    message.error(getErrorMessage(failedResult.reason, 'Không thể khởi tạo màn bán hàng tại quầy'))
  }
})

onBeforeUnmount(() => {
  destroyed = true
  invoiceRequestToken += 1
  productRequestToken += 1
  customerRequestToken += 1
})
</script>

<template>
  <div class="grid gap-4 xl:grid-cols-[330px_minmax(0,1fr)_380px]">
    <NCard class="shadow-sm border border-slate-100" content-style="padding: 20px;">
      <template #header>
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-3">
            <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-sky-50 text-sky-600">
              <NIcon size="22">
                <BagHandleOutline />
              </NIcon>
            </div>
            <div>
              <div class="text-lg font-semibold text-slate-900">
                Bán hàng tại quầy
              </div>
              <div class="text-xs text-slate-500">
                Chọn hóa đơn nháp đang thao tác
              </div>
            </div>
          </div>

          <NSpace>
            <NButton circle secondary type="info" :loading="invoiceLoading" @click="refreshInvoiceContext(selectedInvoiceId)">
              <template #icon>
                <NIcon>
                  <RefreshOutline />
                </NIcon>
              </template>
            </NButton>
            <NButton type="primary" :loading="invoiceActionLoading" @click="handleCreateInvoice">
              <template #icon>
                <NIcon>
                  <AddCircleOutline />
                </NIcon>
              </template>
              Tạo hóa đơn
            </NButton>
          </NSpace>
        </div>
      </template>

      <div class="mb-4 grid grid-cols-2 gap-3">
        <div class="rounded-2xl bg-slate-50 px-4 py-3">
          <div class="text-xs uppercase tracking-wide text-slate-500">
            Hóa đơn nháp
          </div>
          <div class="mt-1 text-2xl font-semibold text-slate-900">
            {{ draftInvoices.length }}
          </div>
        </div>
        <div class="rounded-2xl bg-sky-50 px-4 py-3">
          <div class="text-xs uppercase tracking-wide text-sky-600">
            Đang chọn
          </div>
          <div class="mt-1 truncate text-sm font-semibold text-sky-800">
            {{ invoiceDetail?.maHoaDon || 'Chưa có' }}
          </div>
        </div>
      </div>

      <NAlert v-if="invoiceError" class="mb-4" type="error">
        {{ invoiceError }}
      </NAlert>

      <NSpin :show="invoiceLoading">
        <NScrollbar style="max-height: 640px">
          <div class="flex flex-col gap-3">
            <button
              v-for="invoice in draftInvoices"
              :key="invoice.id"
              type="button"
              class="rounded-2xl border p-4 text-left transition-all"
              :class="selectedInvoiceId === invoice.id
                ? 'border-sky-500 bg-sky-50 shadow-sm'
                : 'border-slate-200 bg-white hover:border-sky-300 hover:bg-slate-50'"
              @click="refreshInvoiceContext(invoice.id)"
            >
              <div class="mb-3 flex items-start justify-between gap-3">
                <div>
                  <div class="font-semibold text-slate-900">
                    {{ invoice.maHoaDon }}
                  </div>
                  <div class="mt-1 text-xs text-slate-500">
                    {{ formatDate(invoice.createdDate) }}
                  </div>
                </div>
                <NTag :type="getInvoiceTagType(invoice.orderStatus)" round>
                  {{ getInvoiceStatusLabel(invoice.orderStatus) }}
                </NTag>
              </div>

              <div class="space-y-1 text-sm text-slate-600">
                <div class="flex justify-between gap-3">
                  <span>Khách hàng</span>
                  <span class="truncate font-medium text-slate-900">{{ invoice.tenKhachHang || 'Khách vãng lai' }}</span>
                </div>
                <div class="flex justify-between gap-3">
                  <span>Nhân viên</span>
                  <span class="truncate font-medium text-slate-900">{{ invoice.tenNhanVien || 'Đang cập nhật' }}</span>
                </div>
                <div class="flex justify-between gap-3">
                  <span>Tổng tiền</span>
                  <span class="font-semibold text-emerald-600">{{ formatCurrency(Number(invoice.tongTienSauGiam || 0)) }}</span>
                </div>
              </div>
            </button>

            <NEmpty
              v-if="!draftInvoices.length"
              description="Chưa có hóa đơn nháp nào"
              class="rounded-2xl border border-dashed border-slate-200 py-10"
            />
          </div>
        </NScrollbar>
      </NSpin>
    </NCard>

    <div class="flex min-w-0 flex-col gap-4">
      <NCard class="shadow-sm border border-slate-100" content-style="padding: 20px;">
        <template #header>
          <div class="flex items-center justify-between gap-3">
            <div>
              <div class="text-lg font-semibold text-slate-900">
                Kho sản phẩm bán tại quầy
              </div>
              <div class="text-xs text-slate-500">
                Dữ liệu lấy trực tiếp từ BE theo tồn kho thực tế
              </div>
            </div>
            <div class="text-sm font-medium text-slate-500">
              {{ productPage.totalElements }} sản phẩm khả dụng
            </div>
          </div>
        </template>

        <div class="mb-4 flex flex-col gap-3 lg:flex-row">
          <NInput
            v-model:value="productFilter.keyword"
            class="flex-1"
            placeholder="Tìm theo tên, mã biến thể hoặc mã sản phẩm"
            clearable
            @keyup.enter="handleSearchProducts"
          >
            <template #prefix>
              <NIcon>
                <SearchOutline />
              </NIcon>
            </template>
          </NInput>
          <NButton secondary type="primary" @click="handleSearchProducts">
            Tìm kiếm
          </NButton>
          <label class="flex items-center gap-2 rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700">
            <input v-model="productFilter.onlyAvailable" type="checkbox">
            Chỉ hiện còn hàng
          </label>
        </div>

        <NAlert v-if="productError" class="mb-4" type="error">
          {{ productError }}
        </NAlert>

        <NSpin :show="productLoading">
          <div v-if="productPage.data.length" class="grid gap-4 md:grid-cols-2">
            <div
              v-for="product in productPage.data"
              :key="product.id"
              class="flex gap-4 rounded-2xl border border-slate-200 bg-white p-4 transition-all hover:border-sky-300 hover:shadow-sm"
            >
              <NAvatar
                :src="resolveImageUrl(product.duongDanAnh)"
                :size="84"
                object-fit="cover"
                :fallback-src="defaultAvatar"
                :style="{ borderRadius: '16px' }"
              />

              <div class="min-w-0 flex-1">
                <div class="line-clamp-2 text-base font-semibold text-slate-900">
                  {{ product.tenSanPham }}
                </div>
                <div class="mt-1 text-xs font-medium uppercase tracking-wide text-slate-500">
                  {{ product.maSanPham || 'SP' }} · {{ product.ma }}
                </div>
                <div class="mt-2 line-clamp-2 text-sm text-slate-600">
                  {{ buildProductSpec(product) }}
                </div>

                <div class="mt-3 flex items-end justify-between gap-3">
                  <div>
                    <div class="text-xs text-slate-500">
                      Tồn kho
                    </div>
                    <div class="text-lg font-semibold text-slate-900">
                      {{ product.soLuong }}
                    </div>
                  </div>

                  <div class="text-right">
                    <div class="text-xs text-slate-500">
                      Giá bán
                    </div>
                    <div class="text-lg font-semibold text-emerald-600">
                      {{ formatCurrency(product.giaHienTai || product.giaBan) }}
                    </div>
                  </div>
                </div>

                <NButton
                  class="mt-4 w-full"
                  type="primary"
                  :loading="productActionId === product.id"
                  :disabled="product.soLuong <= 0"
                  @click="handleAddProduct(product)"
                >
                  <template #icon>
                    <NIcon>
                      <AddCircleOutline />
                    </NIcon>
                  </template>
                  Thêm vào hóa đơn
                </NButton>
              </div>
            </div>
          </div>

          <NEmpty
            v-else
            description="Không có sản phẩm phù hợp với bộ lọc hiện tại"
            class="rounded-2xl border border-dashed border-slate-200 py-12"
          />
        </NSpin>

        <div class="mt-4 flex justify-end">
          <NPagination
            v-model:page="productFilter.page"
            :item-count="productPage.totalElements"
            :page-size="productFilter.size"
          />
        </div>
      </NCard>

      <NCard class="shadow-sm border border-slate-100" content-style="padding: 20px;">
        <template #header>
          <div class="flex items-center justify-between">
            <div>
              <div class="text-lg font-semibold text-slate-900">
                Giỏ hàng hiện tại
              </div>
              <div class="text-xs text-slate-500">
                {{ invoiceDetail?.maHoaDon || 'Chưa chọn hóa đơn' }}
              </div>
            </div>
            <NTag type="info" round>
              {{ selectedInvoiceItems.length }} dòng sản phẩm
            </NTag>
          </div>
        </template>

        <div v-if="!selectedInvoiceId" class="rounded-2xl border border-dashed border-slate-200 py-12">
          <NEmpty description="Tạo hoặc chọn một hóa đơn nháp để bắt đầu bán hàng" />
        </div>

        <div v-else-if="!selectedInvoiceItems.length" class="rounded-2xl border border-dashed border-slate-200 py-12">
          <NEmpty description="Hóa đơn này chưa có sản phẩm nào" />
        </div>

        <NScrollbar v-else style="max-height: 560px">
          <div class="space-y-3">
            <div
              v-for="item in selectedInvoiceItems"
              :key="item.id"
              class="rounded-2xl border border-slate-200 bg-white p-4"
            >
              <div class="flex items-start gap-4">
                <NAvatar
                  :src="resolveImageUrl(item.duongDanAnh)"
                  :size="74"
                  object-fit="cover"
                  :fallback-src="defaultAvatar"
                  :style="{ borderRadius: '16px' }"
                />

                <div class="min-w-0 flex-1">
                  <div class="flex items-start justify-between gap-3">
                    <div>
                      <div class="line-clamp-2 text-base font-semibold text-slate-900">
                        {{ item.tenSanPham }}
                      </div>
                      <div class="mt-1 text-xs font-medium uppercase tracking-wide text-slate-500">
                        {{ item.maSanPhamChiTiet || item.maHoaDonChiTiet }}
                      </div>
                    </div>
                    <NButton
                      quaternary
                      circle
                      type="error"
                      :loading="cartActionId === item.id"
                      @click="handleRemoveItem(item)"
                    >
                      <template #icon>
                        <NIcon>
                          <TrashOutline />
                        </NIcon>
                      </template>
                    </NButton>
                  </div>

                  <div class="mt-2 text-sm text-slate-600">
                    {{ buildProductSpec(item) }}
                  </div>

                  <div class="mt-4 flex flex-wrap items-center justify-between gap-4">
                    <div class="flex items-center gap-2 rounded-2xl bg-slate-50 px-2 py-2">
                      <NButton
                        circle
                        secondary
                        type="default"
                        :disabled="cartActionId === item.id"
                        @click="handleUpdateItemQuantity(item, item.soLuong - 1)"
                      >
                        <template #icon>
                          <NIcon>
                            <RemoveOutline />
                          </NIcon>
                        </template>
                      </NButton>
                      <div class="min-w-[48px] text-center text-base font-semibold text-slate-900">
                        {{ item.soLuong }}
                      </div>
                      <NButton
                        circle
                        secondary
                        type="primary"
                        :loading="cartActionId === item.id"
                        :disabled="item.soLuongTon != null && item.soLuong >= item.soLuongTon"
                        @click="handleUpdateItemQuantity(item, item.soLuong + 1)"
                      >
                        <template #icon>
                          <NIcon>
                            <AddCircleOutline />
                          </NIcon>
                        </template>
                      </NButton>
                    </div>

                    <div class="grid gap-1 text-right">
                      <div class="text-xs text-slate-500">
                        Còn lại {{ item.soLuongTon ?? 0 }} máy
                      </div>
                      <div class="text-sm text-slate-500">
                        {{ formatCurrency(item.gia) }} / máy
                      </div>
                      <div class="text-lg font-semibold text-emerald-600">
                        {{ formatCurrency(item.tongTien) }}
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </NScrollbar>
      </NCard>
    </div>

    <NCard class="shadow-sm border border-slate-100" content-style="padding: 20px;">
      <template #header>
        <div class="flex items-center gap-3">
          <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-emerald-50 text-emerald-600">
            <NIcon size="22">
              <ArrowForwardOutline />
            </NIcon>
          </div>
          <div>
            <div class="text-lg font-semibold text-slate-900">
              Thanh toán hóa đơn
            </div>
            <div class="text-xs text-slate-500">
              Hoàn tất bán hàng tại quầy
            </div>
          </div>
        </div>
      </template>

      <div v-if="!invoiceDetail" class="rounded-2xl border border-dashed border-slate-200 py-12">
        <NEmpty description="Chọn hóa đơn để xem chi tiết thanh toán" />
      </div>

      <div v-else class="space-y-4">
        <div class="rounded-2xl bg-slate-50 p-4">
          <div class="flex items-start justify-between gap-3">
            <div>
              <div class="text-xs uppercase tracking-wide text-slate-500">
                Hóa đơn
              </div>
              <div class="mt-1 text-xl font-semibold text-slate-900">
                {{ invoiceDetail.maHoaDon }}
              </div>
            </div>
            <NTag :type="getInvoiceTagType(invoiceDetail.orderStatus)" round>
              {{ getInvoiceStatusLabel(invoiceDetail.orderStatus) }}
            </NTag>
          </div>

          <div class="mt-3 grid gap-2 text-sm text-slate-600">
            <div class="flex justify-between gap-3">
              <span>Nhân viên</span>
              <span class="font-medium text-slate-900">{{ invoiceDetail.tenNhanVien || 'Đang cập nhật' }}</span>
            </div>
            <div class="flex justify-between gap-3">
              <span>Ngày tạo</span>
              <span class="font-medium text-slate-900">{{ formatDate(invoiceDetail.createdDate) }}</span>
            </div>
          </div>
        </div>

        <div class="rounded-2xl border border-slate-200 p-4">
          <div class="mb-3 flex items-center justify-between">
            <div class="text-sm font-semibold text-slate-900">
              Khách hàng
            </div>
            <NSpace>
              <NButton secondary type="primary" :loading="invoiceActionLoading" @click="openCustomerModal">
                <template #icon>
                  <NIcon>
                    <PersonAddOutline />
                  </NIcon>
                </template>
                Chọn khách
              </NButton>
              <NButton
                v-if="invoiceDetail.khachHangId"
                secondary
                type="warning"
                :loading="invoiceActionLoading"
                @click="handleClearCustomer"
              >
                Bỏ chọn
              </NButton>
            </NSpace>
          </div>

          <div class="space-y-1">
            <div class="text-base font-semibold text-slate-900">
              {{ selectedCustomerName }}
            </div>
            <div class="text-sm text-slate-500">
              {{ invoiceDetail.maKhachHang || 'Khách lẻ tại quầy' }}
            </div>
          </div>
        </div>

        <div class="rounded-2xl border border-slate-200 p-4">
          <div class="mb-3 flex items-center gap-2 text-sm font-semibold text-slate-900">
            <NIcon>
              <TicketOutline />
            </NIcon>
            Phiếu giảm giá
          </div>
          <NSelect
            v-model:value="selectedVoucherId"
            clearable
            :loading="invoiceActionLoading"
            :options="voucherOptions.map(voucher => ({
              label: `${voucher.maPhieuGiamGia} · Giảm ${formatCurrency(Number(voucher.giaTriDuKienGiam || 0))}`,
              value: voucher.id,
            }))"
            placeholder="Chọn voucher áp dụng"
          />

          <div v-if="invoiceDetail.phieuGiamGiaId" class="mt-3 rounded-xl bg-emerald-50 px-3 py-2 text-sm text-emerald-700">
            Đang áp dụng: <strong>{{ invoiceDetail.maPhieuGiamGia }}</strong>
          </div>
        </div>

        <div class="rounded-2xl border border-slate-200 p-4">
          <div class="mb-3 text-sm font-semibold text-slate-900">
            Ghi chú bán hàng
          </div>
          <NInput
            v-model:value="checkoutForm.ghiChu"
            type="textarea"
            :rows="4"
            placeholder="Nhập ghi chú nội bộ hoặc thông tin cần lưu cho hóa đơn"
          />
        </div>

        <div class="rounded-2xl bg-slate-900 p-5 text-white">
          <div class="mb-4 text-sm font-semibold uppercase tracking-wide text-slate-300">
            Tổng kết thanh toán
          </div>

          <div class="space-y-3 text-sm">
            <div class="flex items-center justify-between">
              <span class="text-slate-300">Tiền hàng</span>
              <span>{{ formatCurrency(subtotal) }}</span>
            </div>
            <div class="flex items-center justify-between">
              <span class="text-slate-300">Giảm voucher</span>
              <span class="text-emerald-300">- {{ formatCurrency(discountAmount) }}</span>
            </div>
            <div class="flex items-center justify-between">
              <span class="text-slate-300">Phí vận chuyển</span>
              <span>{{ formatCurrency(shippingFee) }}</span>
            </div>
            <div class="border-t border-slate-700 pt-3">
              <div class="flex items-center justify-between">
                <span class="text-base font-semibold">Cần thanh toán</span>
                <span class="text-2xl font-bold text-emerald-300">{{ formatCurrency(totalAmount) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="grid grid-cols-2 gap-3">
          <NButton
            secondary
            type="error"
            :disabled="!selectedInvoiceId"
            :loading="invoiceActionLoading"
            @click="handleCancelInvoice"
          >
            <template #icon>
              <NIcon>
                <CloseCircleOutline />
              </NIcon>
            </template>
            Hủy hóa đơn
          </NButton>
          <NButton
            type="primary"
            :disabled="!selectedInvoiceItems.length"
            :loading="invoiceActionLoading"
            @click="handleCheckoutInvoice"
          >
            <template #icon>
              <NIcon>
                <CheckmarkCircleOutline />
              </NIcon>
            </template>
            Thanh toán
          </NButton>
        </div>
      </div>
    </NCard>

    <NModal
      v-model:show="customerModalVisible"
      preset="card"
      title="Chọn khách hàng"
      style="width: min(92vw, 920px)"
      segmented
    >
      <div class="space-y-4">
        <NAlert v-if="customerError" type="error">
          {{ customerError }}
        </NAlert>

        <div class="flex gap-3">
          <NInput
            v-model:value="customerFilter.keyword"
            class="flex-1"
            placeholder="Tìm theo tên, mã khách hàng hoặc số điện thoại"
            clearable
            @keyup.enter="handleSearchCustomers"
          >
            <template #prefix>
              <NIcon>
                <SearchOutline />
              </NIcon>
            </template>
          </NInput>
          <NButton secondary type="primary" @click="handleSearchCustomers">
            Tìm kiếm
          </NButton>
        </div>

        <NSpin :show="customerLoading">
          <div v-if="customerRows.length" class="grid gap-3 md:grid-cols-2">
            <button
              v-for="customer in customerRows"
              :key="customer.id"
              type="button"
              class="rounded-2xl border border-slate-200 bg-white p-4 text-left transition-all hover:border-sky-300 hover:bg-slate-50"
              @click="customer.id && handleAssignCustomer(customer.id)"
            >
              <NThing>
                <template #avatar>
                  <NAvatar
                    :src="customer.customerAvatar || defaultAvatar"
                    :size="52"
                    round
                    :fallback-src="defaultAvatar"
                  />
                </template>

                <template #header>
                  <div class="line-clamp-1 text-base font-semibold text-slate-900">
                    {{ customer.customerName }}
                  </div>
                </template>

                <template #description>
                  <div class="space-y-1 text-sm text-slate-500">
                    <div>{{ customer.customerCode || 'Mã khách đang cập nhật' }}</div>
                    <div>{{ customer.customerPhone }}</div>
                    <div>{{ customer.customerEmail || 'Chưa có email' }}</div>
                  </div>
                </template>
              </NThing>
            </button>
          </div>

          <NEmpty
            v-else
            description="Không tìm thấy khách hàng phù hợp"
            class="rounded-2xl border border-dashed border-slate-200 py-12"
          />
        </NSpin>

        <div class="flex justify-end">
          <NPagination
            v-model:page="customerFilter.page"
            :item-count="customerTotal"
            :page-size="customerFilter.size"
          />
        </div>
      </div>
    </NModal>
  </div>
</template>
