<script setup lang="ts">
import { computed, h, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import type { DataTableColumns } from 'naive-ui'
import {
  NAlert,
  NButton,
  NCard,
  NDataTable,
  NEmpty,
  NIcon,
  NInput,
  NPagination,
  NSelect,
  NSkeleton,
  NSpace,
  NTag,
  useMessage,
} from 'naive-ui'
import { Icon } from '@iconify/vue'
import { GetHoaDons, type HoaDonItem } from '@/service/api/admin/hoadon.api'
import { getInvoiceStatusLabel, getInvoiceStatusType, normalizeInvoiceStatusCode, type InvoiceStatusCode } from '@/constants/invoice-status'

const router = useRouter()
const message = useMessage()

const loading = ref(false)
const initialized = ref(false)
const errorMessage = ref('')
const invoices = ref<HoaDonItem[]>([])
const totalItems = ref(0)

const filters = reactive({
  keyword: '',
  loaiDon: null as string | null,
  statusCode: 'ALL' as InvoiceStatusCode | 'ALL',
  page: 1,
  size: 10,
})

const statusOptions = [
  { label: 'Tất cả', value: 'ALL' },
  { label: 'Hóa đơn chờ', value: 'DRAFT' },
  { label: 'Hoàn thành', value: 'COMPLETED' },
  { label: 'Đã hủy', value: 'CANCELLED' },
]

const orderTypeOptions = [
  { label: 'Tất cả loại đơn', value: null },
  { label: 'Tại quầy', value: 'TAI_QUAY' },
  { label: 'Giao hàng', value: 'GIAO_HANG' },
  { label: 'Online', value: 'ONLINE' },
]

let destroyed = false
let fetchSequence = 0
let searchTimer: ReturnType<typeof window.setTimeout> | null = null

const hasFilters = computed(() => Boolean(filters.keyword.trim() || filters.loaiDon || filters.statusCode !== 'ALL'))

function formatCurrency(value?: number | null) {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0,
  }).format(Number(value || 0))
}

function formatDateTime(timestamp?: number | null) {
  if (!timestamp) {
    return '---'
  }
  return new Date(Number(timestamp)).toLocaleString('vi-VN')
}

function normalizeInvoice(item: Partial<HoaDonItem>): HoaDonItem {
  const orderStatusCode = item.orderStatusCode
    ? normalizeInvoiceStatusCode(item.orderStatusCode)
    : item.trangThai === 0
      ? 'CANCELLED'
      : item.ngayThanhToan
        ? 'COMPLETED'
        : 'DRAFT'

  return {
    id: String(item.id || ''),
    maHoaDon: item.maHoaDon || '---',
    tenKhachHang: item.tenKhachHang || 'Khách vãng lai',
    sdtKhachHang: item.sdtKhachHang || item.soDienThoaiNguoiNhan || '---',
    maNhanVien: item.maNhanVien || '---',
    tenNhanVien: item.tenNhanVien || '---',
    tongTien: Number(item.tongTienSauGiam ?? item.tongTien ?? 0),
    loaiHoaDon: String(item.loaiHoaDon || item.loaiDon || 'TAI_QUAY'),
    createdDate: Number(item.createdDate || 0),
    ngayThanhToan: item.ngayThanhToan || null,
    trangThai: Number(item.trangThai ?? 1),
    orderStatusCode,
    tenNguoiNhan: item.tenNguoiNhan || null,
    soDienThoaiNguoiNhan: item.soDienThoaiNguoiNhan || null,
  }
}

async function fetchInvoices() {
  const requestId = ++fetchSequence
  loading.value = true
  errorMessage.value = ''

  try {
    const backendStatus = filters.statusCode === 'CANCELLED' ? 0 : filters.statusCode === 'ALL' ? null : 1
    const response = await GetHoaDons({
      page: filters.page,
      size: filters.size,
      keyword: filters.keyword.trim() || undefined,
      loaiDon: filters.loaiDon,
      status: backendStatus,
      statusCode: filters.statusCode,
    })

    if (destroyed || requestId !== fetchSequence) {
      return
    }

    if (!response?.isSuccess) {
      throw new Error(response?.message || 'Không thể tải danh sách hóa đơn')
    }

    const rawInvoices = response?.data?.data ?? []
    let normalized = rawInvoices.map(normalizeInvoice)

    if (filters.statusCode !== 'ALL') {
      normalized = normalized.filter(item => normalizeInvoiceStatusCode(item.orderStatusCode) === filters.statusCode)
    }

    invoices.value = normalized
    totalItems.value = Number(response?.data?.totalElements ?? normalized.length)
  }
  catch (error) {
    if (destroyed || requestId !== fetchSequence) {
      return
    }

    invoices.value = []
    totalItems.value = 0
    errorMessage.value = error instanceof Error ? error.message : 'Không thể tải danh sách hóa đơn'
  }
  finally {
    if (!destroyed && requestId === fetchSequence) {
      loading.value = false
      initialized.value = true
    }
  }
}

function resetFilters() {
  filters.keyword = ''
  filters.loaiDon = null
  filters.statusCode = 'ALL'
  filters.page = 1
  void fetchInvoices()
}

function handleRefresh() {
  void fetchInvoices()
}

function handleOpenDetail(invoice: HoaDonItem) {
  router.push({
    name: 'orders_detail',
    params: { id: invoice.maHoaDon || invoice.id },
  })
}

watch(
  () => filters.keyword,
  () => {
    if (searchTimer) {
      window.clearTimeout(searchTimer)
    }
    searchTimer = window.setTimeout(() => {
      filters.page = 1
      void fetchInvoices()
    }, 350)
  },
)

watch(
  () => [filters.loaiDon, filters.statusCode],
  () => {
    filters.page = 1
    void fetchInvoices()
  },
)

const columns: DataTableColumns<HoaDonItem> = [
  {
    title: 'Mã hóa đơn',
    key: 'maHoaDon',
    minWidth: 160,
    render: row => h(
      NButton,
      {
        text: true,
        type: 'primary',
        onClick: () => handleOpenDetail(row),
      },
      { default: () => row.maHoaDon || '---' },
    ),
  },
  {
    title: 'Khách hàng',
    key: 'tenKhachHang',
    minWidth: 180,
    render: row => h('div', { class: 'leading-6' }, [
      h('div', { class: 'font-semibold text-slate-800' }, row.tenKhachHang || 'Khách vãng lai'),
      h('div', { class: 'text-xs text-slate-500' }, row.sdtKhachHang || '---'),
    ]),
  },
  {
    title: 'Nhân viên',
    key: 'tenNhanVien',
    minWidth: 150,
    render: row => h('div', { class: 'leading-6' }, [
      h('div', { class: 'font-medium text-slate-800' }, row.tenNhanVien || '---'),
      h('div', { class: 'text-xs text-slate-500' }, row.maNhanVien || '---'),
    ]),
  },
  {
    title: 'Loại đơn',
    key: 'loaiHoaDon',
    width: 130,
    render: row => {
      const labelMap: Record<string, string> = {
        TAI_QUAY: 'Tại quầy',
        GIAO_HANG: 'Giao hàng',
        ONLINE: 'Online',
      }
      return h(NTag, { type: 'info', bordered: false, round: true }, {
        default: () => labelMap[String(row.loaiHoaDon || '').toUpperCase()] || 'Khác',
      })
    },
  },
  {
    title: 'Ngày tạo',
    key: 'createdDate',
    width: 170,
    render: row => formatDateTime(row.createdDate),
  },
  {
    title: 'Tổng tiền',
    key: 'tongTien',
    width: 160,
    align: 'right',
    render: row => h('span', { class: 'font-semibold text-emerald-600' }, formatCurrency(row.tongTien)),
  },
  {
    title: 'Trạng thái',
    key: 'orderStatusCode',
    width: 140,
    render: row => h(
      NTag,
      {
        type: getInvoiceStatusType(row.orderStatusCode),
        bordered: false,
        round: true,
      },
      { default: () => getInvoiceStatusLabel(row.orderStatusCode) },
    ),
  },
  {
    title: 'Thao tác',
    key: 'actions',
    width: 110,
    align: 'center',
    render: row => h(
      NButton,
      {
        secondary: true,
        type: 'primary',
        size: 'small',
        onClick: () => handleOpenDetail(row),
      },
      {
        icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:view' }) }),
        default: () => 'Chi tiết',
      },
    ),
  },
]

onMounted(() => {
  void fetchInvoices()
})

onBeforeUnmount(() => {
  destroyed = true
  fetchSequence += 1
  if (searchTimer) {
    window.clearTimeout(searchTimer)
    searchTimer = null
  }
})
</script>

<template>
  <div class="flex flex-col gap-4">
    <NCard class="shadow-sm border border-slate-100" content-style="padding: 20px;">
      <div class="flex items-center justify-between gap-4">
        <div class="flex items-center gap-3">
          <div class="flex h-11 w-11 items-center justify-center rounded-2xl bg-sky-50 text-sky-600">
            <NIcon size="24">
              <Icon icon="carbon:document" />
            </NIcon>
          </div>
          <div>
            <div class="text-xl font-semibold text-slate-900">
              Quản lý hóa đơn
            </div>
            <div class="text-sm text-slate-500">
              Dữ liệu hóa đơn được đồng bộ trực tiếp từ backend và hiển thị an toàn theo trạng thái tiếng Việt.
            </div>
          </div>
        </div>

        <NSpace>
          <NButton secondary type="primary" @click="handleRefresh">
            <template #icon>
              <NIcon>
                <Icon icon="carbon:rotate" />
              </NIcon>
            </template>
            Tải lại
          </NButton>
          <NButton v-if="hasFilters" secondary type="warning" @click="resetFilters">
            <template #icon>
              <NIcon>
                <Icon icon="carbon:filter-reset" />
              </NIcon>
            </template>
            Xóa bộ lọc
          </NButton>
        </NSpace>
      </div>
    </NCard>

    <NCard class="shadow-sm border border-slate-100" content-style="padding: 20px;">
      <div class="grid gap-4 lg:grid-cols-4">
        <NInput
          v-model:value="filters.keyword"
          placeholder="Tìm theo mã hóa đơn, khách hàng hoặc nhân viên"
          clearable
        >
          <template #prefix>
            <NIcon>
              <Icon icon="carbon:search" />
            </NIcon>
          </template>
        </NInput>

        <NSelect
          v-model:value="filters.loaiDon"
          :options="orderTypeOptions"
          placeholder="Loại đơn"
          clearable
        />

        <NSelect
          v-model:value="filters.statusCode"
          :options="statusOptions"
          placeholder="Trạng thái"
        />

        <div class="flex items-center rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-600">
          Tổng hóa đơn: <span class="ml-2 font-semibold text-slate-900">{{ totalItems }}</span>
        </div>
      </div>
    </NCard>

    <NAlert v-if="errorMessage" type="error" closable @close="errorMessage = ''">
      {{ errorMessage }}
    </NAlert>

    <NCard class="shadow-sm border border-slate-100" content-style="padding: 20px;">
      <template #header>
        <div class="text-lg font-semibold text-slate-900">
          Danh sách hóa đơn
        </div>
      </template>

      <div v-if="loading && !initialized" class="grid gap-3">
        <NSkeleton v-for="index in 5" :key="index" text :repeat="2" />
      </div>

      <template v-else>
        <NDataTable
          v-if="invoices.length"
          :columns="columns"
          :data="invoices"
          :loading="loading"
          :row-key="row => row.id"
          :scroll-x="1200"
          striped
        />

        <div v-else class="rounded-2xl border border-dashed border-slate-200 py-12">
          <NEmpty description="Không có hóa đơn phù hợp với bộ lọc hiện tại" />
        </div>
      </template>

      <div class="mt-4 flex justify-end">
        <NPagination
          v-model:page="filters.page"
          v-model:page-size="filters.size"
          :item-count="totalItems"
          :page-sizes="[10, 20, 30, 50]"
          show-size-picker
          @update:page="handleRefresh"
          @update:page-size="() => { filters.page = 1; handleRefresh() }"
        />
      </div>
    </NCard>
  </div>
</template>
