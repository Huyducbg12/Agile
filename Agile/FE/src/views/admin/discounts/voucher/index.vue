<script setup lang="ts">
import type { DataTableColumns } from 'naive-ui'
import {
  NButton,
  NCard,
  NDataTable,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NPagination,
  NPopconfirm,
  NSelect,
  NSpace,
  NTag,
  NTooltip,
  useMessage,
} from 'naive-ui'
import { Icon } from '@iconify/vue'
import { computed, h, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  changeStatusVoucher,
  getVouchers,
  updateVoucherToStart,
  type ADVoucherResponse,
  type VoucherTargetType,
  type VoucherType,
} from '@/service/api/admin/discount/api.voucher'

type VoucherPhase = 'UPCOMING' | 'ONGOING' | 'PAUSED' | 'ENDED'

const router = useRouter()
const message = useMessage()

const loading = ref(false)
const vouchers = ref<ADVoucherResponse[]>([])
const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
})

const filters = reactive({
  keyword: '',
  typeVoucher: null as VoucherType | null,
  targetType: null as VoucherTargetType | null,
  phase: null as VoucherPhase | null,
})

const typeOptions = [
  { label: 'Tất cả loại', value: null },
  { label: 'Giảm phần trăm', value: 'PERCENTAGE' },
  { label: 'Giảm tiền', value: 'FIXED_AMOUNT' },
]

const targetOptions = [
  { label: 'Tất cả đối tượng', value: null },
  { label: 'Công khai', value: 'ALL_CUSTOMERS' },
  { label: 'Chỉ định khách hàng', value: 'INDIVIDUAL' },
]

const phaseOptions = [
  { label: 'Tất cả trạng thái', value: null },
  { label: 'Sắp diễn ra', value: 'UPCOMING' },
  { label: 'Đang diễn ra', value: 'ONGOING' },
  { label: 'Tạm dừng', value: 'PAUSED' },
  { label: 'Đã kết thúc', value: 'ENDED' },
]

function formatDateTime(value: number | null) {
  if (!value)
    return '--'

  return new Date(value).toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatCurrency(value: number | null) {
  if (value === null || value === undefined)
    return '--'

  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0,
  }).format(value)
}

function getVoucherPhase(row: ADVoucherResponse) {
  const now = Date.now()
  const startDate = row.startDate || 0
  const endDate = row.endDate || 0

  if (endDate > 0 && endDate < now) {
    return { value: 'ENDED' as VoucherPhase, text: 'Đã kết thúc', type: 'default' as const }
  }

  if (row.status === 'INACTIVE') {
    return { value: 'PAUSED' as VoucherPhase, text: 'Tạm dừng', type: 'warning' as const }
  }

  if (startDate > now) {
    return { value: 'UPCOMING' as VoucherPhase, text: 'Sắp diễn ra', type: 'info' as const }
  }

  return { value: 'ONGOING' as VoucherPhase, text: 'Đang diễn ra', type: 'success' as const }
}

const filteredVouchers = computed(() => {
  let items = vouchers.value

  if (filters.typeVoucher) {
    items = items.filter(item => item.typeVoucher === filters.typeVoucher)
  }

  if (filters.targetType) {
    items = items.filter(item => item.targetType === filters.targetType)
  }

  if (filters.phase) {
    items = items.filter(item => getVoucherPhase(item).value === filters.phase)
  }

  return items
})

const pagedVouchers = computed(() => {
  const start = (pagination.page - 1) * pagination.pageSize
  return filteredVouchers.value.slice(start, start + pagination.pageSize)
})

watch(filteredVouchers, (value) => {
  pagination.itemCount = value.length
  const maxPage = Math.max(1, Math.ceil(value.length / pagination.pageSize))
  if (pagination.page > maxPage) {
    pagination.page = 1
  }
}, { immediate: true })

watch(() => pagination.pageSize, () => {
  pagination.page = 1
})

async function fetchData() {
  loading.value = true
  try {
    const response = await getVouchers({
      page: 1,
      size: 200,
      q: filters.keyword || undefined,
    })
    vouchers.value = response.items
  }
  catch (error: any) {
    vouchers.value = []
    message.error(error?.response?.data?.message || 'Không thể tải danh sách phiếu giảm giá')
  }
  finally {
    loading.value = false
  }
}

function resetFilters() {
  filters.keyword = ''
  filters.typeVoucher = null
  filters.targetType = null
  filters.phase = null
  pagination.page = 1
  fetchData()
}

function navigateToAdd() {
  router.push({ name: 'discounts_voucher_add' })
}

function navigateToEdit(id: string) {
  router.push({ name: 'discounts_voucher_edit', params: { id } })
}

function navigateToDetail(id: string) {
  router.push({ name: 'discounts_voucher_detail', params: { id } })
}

async function handleToggleStatus(row: ADVoucherResponse) {
  if (!row.id)
    return

  try {
    await changeStatusVoucher(row.id)
    message.success('Đã cập nhật trạng thái phiếu giảm giá')
    await fetchData()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể cập nhật trạng thái')
  }
}

async function handleStartNow(row: ADVoucherResponse) {
  if (!row.id)
    return

  try {
    await updateVoucherToStart(row.id)
    message.success('Đã kích hoạt phiếu giảm giá ngay')
    await fetchData()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể kích hoạt phiếu giảm giá')
  }
}

const columns: DataTableColumns<ADVoucherResponse> = [
  {
    title: 'STT',
    key: 'index',
    width: 70,
    align: 'center',
    render: (_, index) => (pagination.page - 1) * pagination.pageSize + index + 1,
  },
  {
    title: 'Mã',
    key: 'code',
    width: 130,
    render: row => h('strong', row.code),
  },
  {
    title: 'Tên phiếu',
    key: 'name',
    minWidth: 220,
    ellipsis: { tooltip: true },
  },
  {
    title: 'Loại giảm',
    key: 'typeVoucher',
    width: 140,
    render: row => h(
      NTag,
      {
        type: row.typeVoucher === 'PERCENTAGE' ? 'info' : 'primary',
        bordered: false,
      },
      {
        default: () => row.typeVoucher === 'PERCENTAGE' ? 'Giảm phần trăm' : 'Giảm tiền',
      },
    ),
  },
  {
    title: 'Đối tượng',
    key: 'targetType',
    width: 160,
    render: row => h(
      NTag,
      {
        type: row.targetType === 'ALL_CUSTOMERS' ? 'success' : 'warning',
        bordered: false,
      },
      {
        default: () => row.targetType === 'ALL_CUSTOMERS' ? 'Công khai' : 'Khách hàng chỉ định',
      },
    ),
  },
  {
    title: 'Giá trị giảm',
    key: 'discountValue',
    width: 180,
    render: (row) => {
      if (row.typeVoucher === 'PERCENTAGE') {
        const text = row.maxValue
          ? `${row.discountValue || 0}% | Tối đa ${formatCurrency(row.maxValue)}`
          : `${row.discountValue || 0}%`

        return h('span', text)
      }

      return h('span', formatCurrency(row.discountValue))
    },
  },
  {
    title: 'Khách đã gán',
    key: 'assignedCustomerCount',
    width: 130,
    align: 'center',
  },
  {
    title: 'Khách đã dùng',
    key: 'usedCustomerCount',
    width: 130,
    align: 'center',
  },
  {
    title: 'Thời gian',
    key: 'time',
    width: 210,
    render: row => h('div', { class: 'text-xs leading-5' }, [
      h('div', `Từ: ${formatDateTime(row.startDate)}`),
      h('div', `Đến: ${formatDateTime(row.endDate)}`),
    ]),
  },
  {
    title: 'Trạng thái',
    key: 'phase',
    width: 130,
    align: 'center',
    render: (row) => {
      const phase = getVoucherPhase(row)
      return h(
        NTag,
        { type: phase.type, bordered: false },
        { default: () => phase.text },
      )
    },
  },
  {
    title: 'Thao tác',
    key: 'actions',
    width: 180,
    fixed: 'right',
    align: 'center',
    render: (row) => {
      const phase = getVoucherPhase(row)
      const actions = [
        h(NTooltip, null, {
          trigger: () => h(NButton, {
            size: 'small',
            quaternary: true,
            circle: true,
            onClick: () => {
              if (!row.id)
                return

              if (phase.value === 'ENDED')
                navigateToDetail(row.id)
              else
                navigateToEdit(row.id)
            },
          }, {
            icon: () => h(Icon, { icon: phase.value === 'ENDED' ? 'carbon:view' : 'carbon:edit' }),
          }),
          default: () => phase.value === 'ENDED' ? 'Xem chi tiết' : 'Chỉnh sửa',
        }),
      ]

      if (phase.value === 'UPCOMING') {
        actions.push(h(NPopconfirm, {
          positiveText: 'Kích hoạt',
          negativeText: 'Hủy',
          onPositiveClick: () => handleStartNow(row),
        }, {
          trigger: () => h(NTooltip, null, {
            trigger: () => h(NButton, {
              size: 'small',
              type: 'success',
              quaternary: true,
              circle: true,
            }, {
              icon: () => h(Icon, { icon: 'carbon:play-filled-alt' }),
            }),
            default: () => 'Kích hoạt ngay',
          }),
          default: () => 'Kích hoạt phiếu giảm giá ngay bây giờ?',
        }))
      }

      if (phase.value !== 'ENDED') {
        actions.push(h(NPopconfirm, {
          positiveText: 'Đồng ý',
          negativeText: 'Hủy',
          onPositiveClick: () => handleToggleStatus(row),
        }, {
          trigger: () => h(NTooltip, null, {
            trigger: () => h(NButton, {
              size: 'small',
              type: row.status === 'ACTIVE' ? 'warning' : 'primary',
              quaternary: true,
              circle: true,
            }, {
              icon: () => h(Icon, { icon: row.status === 'ACTIVE' ? 'carbon:pause-filled' : 'carbon:play-filled' }),
            }),
            default: () => row.status === 'ACTIVE' ? 'Tạm dừng' : 'Tiếp tục',
          }),
          default: () => row.status === 'ACTIVE'
            ? 'Bạn có chắc chắn muốn tạm dừng phiếu giảm giá này?'
            : 'Bạn có chắc chắn muốn tiếp tục phiếu giảm giá này?',
        }))
      }

      return h('div', { class: 'flex items-center justify-center gap-1' }, actions)
    },
  },
]

onMounted(() => {
  fetchData()
})
</script>

<template>
  <div class="flex flex-col gap-4">
    <NCard class="shadow-sm border-none">
      <NSpace vertical :size="8">
        <NSpace align="center">
          <NIcon size="24" class="text-sky-700">
            <Icon icon="icon-park-outline:ticket" />
          </NIcon>
          <span class="text-2xl font-semibold text-slate-900">Quản lý phiếu giảm giá</span>
        </NSpace>
        <span class="text-slate-500">Giữ cấu trúc quản trị từ project C, nhưng đã map lại theo API voucher của backend hiện tại.</span>
      </NSpace>
    </NCard>

    <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border border-slate-100">
      <template #header-extra>
        <div class="mr-5">
          <NSpace>
            <NButton secondary type="primary" @click="fetchData">
              <template #icon>
                <NIcon>
                  <Icon icon="carbon:search" />
                </NIcon>
              </template>
              Tìm kiếm
            </NButton>
            <NButton secondary @click="resetFilters">
              <template #icon>
                <NIcon>
                  <Icon icon="carbon:filter-reset" />
                </NIcon>
              </template>
              Làm mới
            </NButton>
          </NSpace>
        </div>
      </template>

      <NForm label-placement="top">
        <div class="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">
          <NFormItem label="Từ khóa">
            <NInput
              v-model:value="filters.keyword"
              placeholder="Tên hoặc mã phiếu giảm giá"
              clearable
              @keyup.enter="fetchData"
            />
          </NFormItem>

          <NFormItem label="Loại giảm">
            <NSelect v-model:value="filters.typeVoucher" :options="typeOptions" />
          </NFormItem>

          <NFormItem label="Đối tượng">
            <NSelect v-model:value="filters.targetType" :options="targetOptions" />
          </NFormItem>

          <NFormItem label="Trạng thái hiển thị">
            <NSelect v-model:value="filters.phase" :options="phaseOptions" />
          </NFormItem>
        </div>
      </NForm>
    </NCard>

    <NCard title="Danh sách phiếu giảm giá" class="shadow-sm border border-slate-100">
      <template #header-extra>
        <div class="mr-5">
          <NSpace>
            <NButton type="primary" @click="navigateToAdd">
              <template #icon>
                <NIcon>
                  <Icon icon="carbon:add" />
                </NIcon>
              </template>
              Tạo mới
            </NButton>
            <NButton secondary type="info" @click="fetchData">
              <template #icon>
                <NIcon>
                  <Icon icon="carbon:rotate" />
                </NIcon>
              </template>
              Tải lại
            </NButton>
          </NSpace>
        </div>
      </template>

      <NDataTable
        :columns="columns"
        :data="pagedVouchers"
        :loading="loading"
        :pagination="false"
        :scroll-x="1450"
        striped
      />

      <div class="mt-4 flex justify-end">
        <NPagination
          v-model:page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :item-count="pagination.itemCount"
          :page-sizes="[5, 10, 20, 50]"
          show-size-picker
        />
      </div>
    </NCard>
  </div>
</template>
