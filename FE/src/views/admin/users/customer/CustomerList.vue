<script setup lang="tsx">
import { debounce } from 'lodash'
import { h, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  NAvatar,
  NButton,
  NCard,
  NDataTable,
  NEmpty,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NPagination,
  NPopconfirm,
  NRadio,
  NRadioGroup,
  NSelect,
  NSpace,
  NSwitch,
  NTag,
  NTooltip,
  useDialog,
  useMessage,
} from 'naive-ui'
import { Icon } from '@iconify/vue'
import defaultAvatar from '@/assets/svg/default-avatar.svg'
import { deleteCustomer, getCustomers, resetCustomerPassword, updateCustomer } from '@/service/api/admin/users/customer/customer'
import type { Customer } from '@/service/api/admin/users/customer/customer'
import { normalizeTextInput } from '@/utils/user-form'

const router = useRouter()
const message = useMessage()
const dialog = useDialog()

const customers = ref<Customer[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)
const loadError = ref('')

const filter = reactive({
  keyword: '',
  customerGender: null as string | null,
  customerStatus: null as number | null,
})

function formatDate(value?: string) {
  if (!value) {
    return '---'
  }
  return new Date(value).toLocaleDateString('vi-VN')
}

async function fetchCustomers() {
  loading.value = true
  loadError.value = ''
  try {
    const res = await getCustomers({
      page: currentPage.value,
      size: pageSize.value,
      keyword: normalizeTextInput(filter.keyword) || undefined,
      customerGender: filter.customerGender,
      customerStatus: filter.customerStatus,
    })

    customers.value = res.data.data.data || []
    totalElements.value = res.data.data.totalElements || 0
  }
  catch (error: any) {
    customers.value = []
    totalElements.value = 0
    loadError.value = error?.response?.data?.message || 'Không thể tải danh sách khách hàng.'
    message.error(loadError.value)
  }
  finally {
    loading.value = false
  }
}

const handleSearch = debounce(() => {
  currentPage.value = 1
  fetchCustomers()
}, 400)

function handlePageChange(page: number) {
  currentPage.value = page
  fetchCustomers()
}

function handlePageSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  fetchCustomers()
}

function handleGenderChange(value: string | null) {
  filter.customerGender = value
  currentPage.value = 1
  fetchCustomers()
}

function handleStatusChangeFilter(value: number | null) {
  filter.customerStatus = value
  currentPage.value = 1
  fetchCustomers()
}

function resetFilters() {
  filter.keyword = ''
  filter.customerGender = null
  filter.customerStatus = null
  currentPage.value = 1
  fetchCustomers()
}

function navigateToAdd() {
  router.push('/users/customer/add')
}

function navigateToEdit(row: Customer) {
  router.push(`/users/customer/edit/${row.id}`)
}

function navigateToDetail(row: Customer) {
  router.push(`/users/customer/detail/${row.id}`)
}

async function handleStatusChange(row: Customer) {
  if (!row.id) {
    return
  }

  try {
    loading.value = true
    const nextStatus = row.customerStatus === 1 ? 0 : 1
    await updateCustomer(row.id, {
      ...row,
      customerStatus: nextStatus,
    })
    row.customerStatus = nextStatus
    message.success('Cập nhật trạng thái thành công.')
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Cập nhật trạng thái thất bại.')
  }
  finally {
    loading.value = false
  }
}

function handleDeleteCustomer(row: Customer) {
  if (!row.id) {
    return
  }

  dialog.warning({
    title: 'Xóa khách hàng',
    content: `Bạn có chắc chắn muốn xóa khách hàng ${row.customerName}?`,
    positiveText: 'Xóa',
    negativeText: 'Hủy',
    async onPositiveClick() {
      try {
        await deleteCustomer(row.id)
        message.success('Xóa khách hàng thành công.')
        await fetchCustomers()
      }
      catch (error: any) {
        message.error(error?.response?.data?.message || 'Không thể xóa khách hàng.')
      }
    },
  })
}

function handleResetPassword(row: Customer) {
  if (!row.id) {
    return
  }

  dialog.warning({
    title: 'Đặt lại mật khẩu',
    content: `Bạn có chắc chắn muốn đặt lại mật khẩu cho khách hàng ${row.customerName}?`,
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    async onPositiveClick() {
      try {
        const result = await resetCustomerPassword(row.id as string)
        dialog.success({
          title: 'Đặt lại mật khẩu thành công',
          content: `Tài khoản: ${result.username}\nMật khẩu tạm thời: ${result.temporaryPassword}`,
          positiveText: 'Đã hiểu',
        })
      }
      catch (error: any) {
        message.error(error?.response?.data?.message || 'Không thể đặt lại mật khẩu khách hàng.')
      }
    },
  })
}

const columns = [
  {
    title: 'STT',
    key: 'stt',
    width: 60,
    align: 'center',
    render: (_row: Customer, index: number) => index + 1 + (currentPage.value - 1) * pageSize.value,
  },
  {
    title: 'Khách hàng',
    key: 'customerName',
    minWidth: 240,
    sorter: (a: Customer, b: Customer) => (a.customerName || '').localeCompare(b.customerName || ''),
    render: (row: Customer) => h(NSpace, { align: 'center' }, {
      default: () => [
        h(NAvatar, {
          round: true,
          size: 'medium',
          src: row.customerAvatar,
          fallbackSrc: defaultAvatar,
        }),
        h('div', [
          h('div', { class: 'font-semibold' }, row.customerName),
          h('div', { class: 'text-xs text-slate-400' }, row.customerCode || '---'),
        ]),
      ],
    }),
  },
  {
    title: 'Giới tính',
    key: 'customerGender',
    width: 110,
    align: 'center',
    render: (row: Customer) => h(
      NTag,
      { type: row.customerGender === 'NAM' ? 'info' : 'warning', bordered: false, size: 'small' },
      { default: () => row.customerGender === 'NAM' ? 'Nam' : 'Nữ' },
    ),
  },
  {
    title: 'Ngày sinh',
    key: 'customerBirthday',
    width: 120,
    align: 'center',
    sorter: (a: Customer, b: Customer) =>
      new Date(a.customerBirthday || '').getTime() - new Date(b.customerBirthday || '').getTime(),
    render: (row: Customer) => formatDate(row.customerBirthday),
  },
  {
    title: 'Liên hệ',
    key: 'contact',
    minWidth: 240,
    render: (row: Customer) => h('div', { class: 'text-sm' }, [
      h('div', row.customerPhone || '---'),
      h('div', { class: 'text-slate-400 mt-1' }, row.customerEmail || '---'),
    ]),
  },
  {
    title: 'Trạng thái',
    key: 'customerStatus',
    width: 130,
    align: 'center',
    render: (row: Customer) => h(
      NPopconfirm,
      {
        positiveText: 'Đồng ý',
        negativeText: 'Hủy',
        onPositiveClick: () => handleStatusChange(row),
      },
      {
        trigger: () => h(NSwitch, { value: row.customerStatus === 1, size: 'small', loading: loading.value }),
        default: () => `Bạn có chắc muốn ${row.customerStatus === 1 ? 'ngưng hoạt động' : 'kích hoạt'} khách hàng này?`,
      },
    ),
  },
  {
    title: 'Thao tác',
    key: 'actions',
    width: 220,
    align: 'center',
    render: (row: Customer) => h(NSpace, { justify: 'center' }, {
      default: () => [
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'info',
            circle: true,
            onClick: () => navigateToDetail(row),
          }, {
            icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:view' }) }),
          }),
          default: () => 'Xem chi tiết',
        }),
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'warning',
            circle: true,
            onClick: () => navigateToEdit(row),
          }, {
            icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:edit' }) }),
          }),
          default: () => 'Cập nhật khách hàng',
        }),
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'primary',
            circle: true,
            onClick: () => handleResetPassword(row),
          }, {
            icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:password' }) }),
          }),
          default: () => 'Reset mật khẩu',
        }),
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'error',
            circle: true,
            onClick: () => handleDeleteCustomer(row),
          }, {
            icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:trash-can' }) }),
          }),
          default: () => 'Xóa khách hàng',
        }),
      ],
    }),
  },
]

onMounted(() => {
  fetchCustomers()
})
</script>

<template>
  <div>
    <NCard class="mb-3">
      <NSpace vertical :size="8">
        <NSpace align="center">
          <NIcon size="24" class="text-sky-700">
            <Icon icon="carbon:user-multiple" />
          </NIcon>
          <span style="font-weight: 600; font-size: 24px">Quản lý Khách hàng</span>
        </NSpace>
        <span>Danh sách khách hàng được tổ chức lại theo đúng flow admin hiện tại của dự án.</span>
      </NSpace>
    </NCard>

    <NCard title="Bộ lọc tìm kiếm" class="rounded-2xl shadow-md mb-4">
      <template #header-extra>
        <div class="mr-5">
          <NTooltip trigger="hover" placement="top">
            <template #trigger>
              <NButton size="large" circle secondary type="primary" class="transition-all hover:scale-110" @click="resetFilters">
                <NIcon size="24">
                  <Icon icon="carbon:filter-reset" />
                </NIcon>
              </NButton>
            </template>
            Làm mới bộ lọc
          </NTooltip>
        </div>
      </template>

      <NForm label-placement="top" :model="filter">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mt-2">
          <NFormItem label="Từ khóa">
            <NInput v-model:value="filter.keyword" placeholder="Tên, mã khách hàng hoặc số điện thoại" clearable @input="handleSearch" />
          </NFormItem>
          <NFormItem label="Giới tính">
            <NSelect
              v-model:value="filter.customerGender"
              clearable
              placeholder="Tất cả"
              :options="[
                { label: 'Nam', value: 'NAM' },
                { label: 'Nữ', value: 'NU' },
              ]"
              @update:value="handleGenderChange"
            />
          </NFormItem>
          <NFormItem label="Trạng thái">
            <NRadioGroup v-model:value="filter.customerStatus" @update:value="handleStatusChangeFilter">
              <NSpace>
                <NRadio :value="null">Tất cả</NRadio>
                <NRadio :value="1">Hoạt động</NRadio>
                <NRadio :value="0">Ngưng</NRadio>
              </NSpace>
            </NRadioGroup>
          </NFormItem>
        </div>
      </NForm>
    </NCard>

    <NCard title="Danh sách khách hàng" class="border rounded-3">
      <template #header-extra>
        <div class="mr-5">
          <NSpace>
            <NButton type="primary" secondary class="rounded-full px-3 group" @click="navigateToAdd">
              <template #icon>
                <NIcon size="24">
                  <Icon icon="carbon:add" />
                </NIcon>
              </template>
              <span class="max-w-0 overflow-hidden whitespace-nowrap opacity-0 transition-all group-hover:max-w-[150px] group-hover:opacity-100 group-hover:ml-2">Thêm mới</span>
            </NButton>
            <NButton type="info" secondary class="rounded-full px-3 group" @click="fetchCustomers">
              <template #icon>
                <NIcon size="24">
                  <Icon icon="carbon:rotate" />
                </NIcon>
              </template>
              <span class="max-w-0 overflow-hidden whitespace-nowrap opacity-0 transition-all group-hover:max-w-[150px] group-hover:opacity-100 group-hover:ml-2">Tải lại</span>
            </NButton>
          </NSpace>
        </div>
      </template>

      <NDataTable :columns="columns" :data="customers" :loading="loading" :row-key="(row) => row.id" :pagination="false" striped :scroll-x="1100">
        <template #empty>
          <NEmpty :description="loadError || 'Chưa có khách hàng phù hợp với bộ lọc hiện tại.'" />
        </template>
      </NDataTable>

      <div class="flex justify-end mt-4">
        <NPagination
          v-model:page="currentPage"
          v-model:page-size="pageSize"
          :item-count="totalElements"
          :page-sizes="[5, 10, 20, 50]"
          show-size-picker
          @update:page="handlePageChange"
          @update:page-size="handlePageSizeChange"
        />
      </div>
    </NCard>
  </div>
</template>
